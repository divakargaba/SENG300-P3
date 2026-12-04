package campusplan.application.scheduling;

import java.util.Optional;

// checking that the room is not closed at the proposed time (CR-01). overlapping closures act as one.
public final class RoomOpenRule implements CandidateRule {
    @Override
    public String name() {
        return "room closure"; // name for logs and rejection counts
    }

    @Override
    public Kind kind() { // a closed room is a room problem, so it is counted with the room rejections
        return Kind.ROOM;
    }

    @Override // names the first closure that overlaps so the organizer can see why the room is out
    public Optional<String> check(Candidate candidate, PlanningContext context) {
        return context.state().closures().stream()
                .filter(closure -> closure.overlaps(candidate.room().id(), candidate.date(), candidate.start(), candidate.end()))
                .findFirst()
                .map(closure -> candidate.room().name() + " is closed " + closure.start() + "-" + closure.end());
    }
}
