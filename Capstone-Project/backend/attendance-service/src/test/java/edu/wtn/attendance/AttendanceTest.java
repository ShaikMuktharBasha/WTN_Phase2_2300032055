package edu.wtn.attendance;


import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AttendanceTest {
    @Test void lateCountsAsAttendedAndThresholdUsesTrueRatio() {
        var present=entry(Attendance.Status.PRESENT);
        var late=entry(Attendance.Status.LATE);
        var absent=entry(Attendance.Status.ABSENT);
        var result=AttendanceService.summarize(List.of(present,late,absent),75);
        assertEquals(2,result.attended());
        assertEquals(66.67,result.percentage());
        assertTrue(result.low());
        assertFalse(AttendanceService.summarize(List.of(),75).low());
        assertFalse(AttendanceService.summarize(List.of(present,late,present,absent),75).low());
    }

    private Attendance entry(Attendance.Status status) {
        var row=new Attendance();
        row.status=status;
        return row;
    }
}
