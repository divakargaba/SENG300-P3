package campusplan.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Room rules: capacity and name ranges with their boundaries, required
 * fields, immutable features, and how reservations of one room may or may not
 * overlap at the domain level (AppState).
 */
class RoomTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 16);

    // ------------------------------------------------------------ capacity range

    /** 1 and 100 are the smallest and largest capacities allowed. */
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 99, 100})
    void capacitiesFromOneToOneHundredAreAccepted(int capacity) {
        assertEquals(capacity, new Room("r1", "Room", capacity, Set.of()).capacity());
    }

    /** One below the lowest and one above the highest are rejected, as is a negative capacity. */
    @ParameterizedTest
    @ValueSource(ints = {0, -1, 101, 1000})
    void capacitiesOutsideOneToOneHundredAreRejected(int capacity) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Room("r1", "Room", capacity, Set.of()));
        assertEquals("Room capacity must be 1-100.", error.getMessage());
    }

    // ------------------------------------------------------------ name and ID

    @Test
    void namesFromOneToSixtyCharactersAreAccepted() {
        assertEquals("x", new Room("r1", "x", 1, Set.of()).name());
        assertEquals("x".repeat(60), new Room("r1", "x".repeat(60), 1, Set.of()).name());
    }

    @Test
    void aSixtyOneCharacterNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Room("r1", "x".repeat(61), 1, Set.of()));
    }

    /** Trimming happens before the length check, so padding does not count. */
    @Test
    void namesAndIdsAreTrimmedBeforeTheLengthCheck() {
        Room room = new Room(" r1 ", "  " + "x".repeat(60) + "  ", 1, Set.of());
        assertEquals("r1", room.id());
        assertEquals("x".repeat(60), room.name());
    }

    @Test
    void blankOrMissingNameAndIdAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Room("r1", null, 1, Set.of()));
        assertThrows(IllegalArgumentException.class, () -> new Room("r1", "   ", 1, Set.of()));
        assertThrows(IllegalArgumentException.class, () -> new Room(null, "Room", 1, Set.of()));
        assertThrows(IllegalArgumentException.class, () -> new Room("", "Room", 1, Set.of()));
    }

    // ------------------------------------------------------------ features

    @Test
    void featuresAreCopiedAndCannotBeChanged() {
        Set<Feature> features = new HashSet<>(Set.of(Feature.WHITEBOARD));
        Room room = new Room("r1", " Study Room ", 1, features);
        features.clear();
        assertEquals("Study Room", room.name());
        assertEquals(Set.of(Feature.WHITEBOARD), room.features());
        assertThrows(UnsupportedOperationException.class, () -> room.features().clear());
    }

    @Test
    void noFeaturesAndEveryFeatureAreBothAccepted() {
        assertEquals(Set.of(), new Room("r1", "Room", 1, Set.of()).features());
        assertEquals(EnumSet.allOf(Feature.class),
                new Room("r1", "Room", 1, EnumSet.allOf(Feature.class)).features());
    }

    @Test
    void missingFeatureSetOrNullFeatureIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Room("r1", "Room", 1, null));
        Set<Feature> invalid = new HashSet<>();
        invalid.add(null);
        assertThrows(IllegalArgumentException.class, () -> new Room("r1", "Room", 1, invalid));
    }

    // ------------------------------------------------------------ reservation overlap in one room

    /**
     * A 60-minute booking holds Cedar from 13:00 to 14:00. A second 60-minute booking in Cedar
     * that overlaps it in any way is rejected.
     *
     * 13:00 identical time
     * 13:30 starts inside, ends after
     * 12:30 starts before, ends inside
     */
    @ParameterizedTest
    @CsvSource({"13:00", "13:30", "12:30"})
    void overlappingBookingsInTheSameRoomAreRejected(String secondStart) {
        DraftEvent first = event("e1").scheduledAt("R1", DAY, LocalTime.of(13, 0));
        DraftEvent second = event("e2").scheduledAt("R1", DAY, LocalTime.parse(secondStart));
        assertThrows(IllegalArgumentException.class, () -> state(first, second));
    }

    /** Booking boundaries are half-open: 12:00-13:00 and 14:00-15:00 both touch 13:00-14:00 without overlapping. */
    @Test
    void backToBackBookingsInTheSameRoomAreAllowed() {
        AppState state = state(
                event("e1").scheduledAt("R1", DAY, LocalTime.of(13, 0)),
                event("e2").scheduledAt("R1", DAY, LocalTime.of(12, 0)),
                event("e3").scheduledAt("R1", DAY, LocalTime.of(14, 0)));
        assertEquals(3, state.events().size());
    }

    @Test
    void theSameTimeInAnotherRoomOrOnAnotherDayIsAllowed() {
        AppState state = state(
                event("e1").scheduledAt("R1", DAY, LocalTime.of(13, 0)),
                event("e2").scheduledAt("R2", DAY, LocalTime.of(13, 0)),
                event("e3").scheduledAt("R1", DAY.plusDays(1), LocalTime.of(13, 0)));
        assertEquals(3, state.events().size());
    }

    /** A cancelled booking no longer holds the room. */
    @Test
    void aCancelledBookingFreesTheRoom() {
        AppState state = state(
                event("e1").scheduledAt("R1", DAY, LocalTime.of(13, 0)).cancelled(),
                event("e2").scheduledAt("R1", DAY, LocalTime.of(13, 0)));
        assertEquals(2, state.events().size());
    }

    // ------------------------------------------------------------ helpers

    /** A 60-minute event for two students that may be scheduled on DAY or the day after. */
    private static DraftEvent event(String id) {
        return new DraftEvent(id, "Event " + id, List.of("s1", "s2"), DAY, DAY.plusDays(1), 60, Set.of(), 2);
    }

    private static AppState state(DraftEvent... events) {
        return new AppState(
                List.of(new Student("s1", "A", "a@x.ca"), new Student("s2", "B", "b@x.ca")),
                List.of(new Room("R1", "Cedar", 4, Set.of()), new Room("R2", "Maple", 4, Set.of())),
                List.of(), List.of(events));
    }
}
