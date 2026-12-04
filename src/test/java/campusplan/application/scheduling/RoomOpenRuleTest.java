package campusplan.application.scheduling;

import campusplan.domain.AppState;
import campusplan.domain.AttendanceResponse;
import campusplan.domain.DraftEvent;
import campusplan.domain.RoomClosure;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static campusplan.application.scheduling.PlanFixture.*;
import static org.junit.jupiter.api.Assertions.*;

/** Closures in the suggestion engine, and alternatives for an event that is already scheduled (CR-01, CR-02). */
class RoomOpenRuleTest {
    private static final LocalTime NINE = LocalTime.of(9, 0);
    private final SuggestionEngine engine = SuggestionEngine.standard();

    private static RoomClosure closure(String id, String room, String start, String end) {
        return new RoomClosure(id, room, DAY, LocalTime.parse(start), LocalTime.parse(end));
    }

    private static AppState state(List<DraftEvent> events, List<RoomClosure> closures) {
        return new AppState(students(4), List.of(room("R1", 4), room("R2", 6)),
                freeAll(ids(1, 4), DAY, "09:00", "12:00"), events, closures, List.of());
    }

    @Test
    void aClosedRoomIsNotSuggestedAndIsCountedAsARoomRejection() {
        DraftEvent draft = draft("e1", ids(1, 4), 60, 2);
        SuggestionResult open = engine.suggest(state(List.of(draft), List.of()), draft);
        assertEquals("R1", open.suggestions().getFirst().candidate().room().id());
        assertEquals(0, (int) open.rejectionsByRule().get("room closure"));

        // closing R1 09:00-10:00 rejects the 08:30, 09:00 and 09:30 starts. 08:00 and 10:00 only touch it.
        SuggestionResult closed = engine.suggest(state(List.of(draft), List.of(closure("c1", "R1", "09:00", "10:00"))), draft);
        assertEquals(3, (int) closed.rejectionsByRule().get("room closure"));
        assertEquals(open.roomRejections() + 3, closed.roomRejections());
        assertEquals("R2", closed.suggestions().getFirst().candidate().room().id());
        assertTrue(closed.suggestions().stream().anyMatch(s -> s.candidate().room().id().equals("R1")
                && s.candidate().start().equals(LocalTime.of(10, 0))));
        assertTrue(closed.suggestions().stream().noneMatch(s -> s.candidate().room().id().equals("R1")
                && s.candidate().start().equals(NINE)));
    }

    @Test
    void theRejectionNamesTheRoomAndTheClosedTime() {
        DraftEvent draft = draft("e1", ids(1, 4), 60, 2);
        AppState state = state(List.of(draft), List.of(closure("c1", "R1", "09:30", "11:00")));
        String reason = engine.rejection(state, draft, new Candidate(room("R1", 4), DAY, NINE, LocalTime.of(10, 0)))
                .orElseThrow();
        assertEquals("Room R1 is closed 09:30-11:00", reason);
        assertTrue(engine.rejection(state, draft, new Candidate(room("R2", 6), DAY, NINE, LocalTime.of(10, 0))).isEmpty());
    }

    @Test
    void overlappingClosuresBlockTheirWholeUnion() {
        DraftEvent draft = draft("e1", ids(1, 4), 60, 2);
        AppState state = state(List.of(draft), List.of(closure("c1", "R1", "09:00", "10:30"),
                closure("c2", "R1", "10:00", "12:00"), closure("c3", "R2", "09:00", "12:00")));
        SuggestionResult result = engine.suggest(state, draft);
        // students are only free 09:00-12:00, and both rooms are closed for all of it
        assertTrue(result.isEmpty());
        assertTrue(result.noResultReport().contains("rejected for room constraints"));
    }

    @Test
    void replacementsLeaveOutTheCurrentPlanAndIgnoreOnlyTheEventsOwnBookingAndAcceptances() {
        DraftEvent event = draft("e1", ids(1, 4), 60, 2).scheduledAt("R1", DAY, NINE)
                .withResponse("s1", AttendanceResponse.ACCEPTED);
        DraftEvent other = draft("e2", ids(1, 4), 60, 2).scheduledAt("R2", DAY, NINE)
                .withResponse("s2", AttendanceResponse.ACCEPTED);
        AppState state = state(List.of(event, other), List.of());
        SuggestionResult result = engine.suggestReplacements(state, event);
        // the current room and time is never offered back
        assertTrue(result.suggestions().stream().noneMatch(s -> s.candidate().room().id().equals("R1")
                && s.candidate().start().equals(NINE)));
        // R2 at 09:00 belongs to the other event, so that conflict still applies
        assertTrue(result.suggestions().stream().noneMatch(s -> s.candidate().room().id().equals("R2")
                && s.candidate().start().equals(NINE)));
        // R1 at 09:30 overlaps only this event's own booking, so it is allowed
        LocalTime halfPast = LocalTime.of(9, 30);
        assertTrue(engine.rejection(state, event, new Candidate(room("R1", 4), DAY, halfPast, halfPast.plusHours(1)))
                .isEmpty());
        // s1 accepted this event, which does not count against them; s2 accepted the other one, which does
        var attendance = new PlanningContext(state, event).attendance(DAY, halfPast, halfPast.plusHours(1));
        assertTrue(attendance.eligible().stream().anyMatch(student -> student.id().equals("s1")));
        assertTrue(attendance.ineligible().stream().anyMatch(entry -> entry.student().id().equals("s2")));
        // one start is left out of the count compared with a plain search
        assertEquals(engine.suggest(state, event).candidatesConsidered() - 1, result.candidatesConsidered());
    }

    @Test
    void replacementsRespectClosuresAndCanComeBackEmpty() {
        DraftEvent event = draft("e1", ids(1, 4), 60, 2).scheduledAt("R1", DAY, NINE);
        AppState state = state(List.of(event), List.of(closure("c1", "R1", "08:00", "22:00"),
                closure("c2", "R2", "08:00", "22:00")));
        SuggestionResult result = engine.suggestReplacements(state, event);
        assertTrue(result.isEmpty());
        assertEquals(0, result.attendanceRejections());
        assertEquals(result.candidatesConsidered(), result.roomRejections());
    }

    @Test
    void onlyAScheduledEventCanBeReplanned() {
        DraftEvent draft = draft("e1", ids(1, 4), 60, 2);
        assertThrows(IllegalArgumentException.class, () -> engine.suggestReplacements(state(List.of(draft), List.of()), draft));
    }
}
