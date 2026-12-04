package campusplan.domain;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A time when one room cannot be used, on one date (CR-01).
 *
 * A closure follows the same interval rules as availability: one date, inside 08:00-22:00,
 * 30-minute boundaries and start before end. Intervals are half open, so a closure ending at
 * 14:00 does not touch an event starting at 14:00.
 *
 * @param id generated ID, used to remove the closure later
 * @param roomId the room that is closed
 * @param date the single date the closure is on
 * @param start start time (inclusive)
 * @param end end time (exclusive)
 */
public record RoomClosure(String id, String roomId, LocalDate date, LocalTime start, LocalTime end) {
    public RoomClosure {
        id = Rules.text(id, "Closure ID", Integer.MAX_VALUE);
        roomId = Rules.text(roomId, "Room ID", Integer.MAX_VALUE);
        Rules.present(date, "Closure date");
        Rules.present(start, "Start time");
        Rules.present(end, "End time");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        if (start.isBefore(LocalTime.of(8, 0)) || end.isAfter(LocalTime.of(22, 0))) {
            throw new IllegalArgumentException("A closure must be within 08:00-22:00.");
        }
        if (!boundary(start) || !boundary(end)) {
            throw new IllegalArgumentException("Times must use 30-minute boundaries.");
        }
    }

    private static boolean boundary(LocalTime time) {
        return time.getMinute() % 30 == 0 && time.getSecond() == 0 && time.getNano() == 0;
    }

    /** True when this closure is for the given room and its time overlaps the half-open interval. */
    public boolean overlaps(String room, LocalDate day, LocalTime from, LocalTime to) {
        return roomId.equals(room) && date.equals(day) && start.isBefore(to) && from.isBefore(end);
    }

    /** True when the other closure is for the same room, date, start and end. IDs are not compared. */
    public boolean samePeriod(RoomClosure other) {
        return roomId.equals(other.roomId) && date.equals(other.date)
                && start.equals(other.start) && end.equals(other.end);
    }
}
