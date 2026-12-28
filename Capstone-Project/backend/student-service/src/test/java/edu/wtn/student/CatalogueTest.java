package edu.wtn.student;


import edu.wtn.common.Outbox;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogueTest {
    @Test void unavailableDependencyOpensAndRecovers() {
        var courses=mock(CourseClient.class);
        var config=CircuitBreakerConfig.custom().slidingWindowSize(2).minimumNumberOfCalls(2)
            .permittedNumberOfCallsInHalfOpenState(2).build();
        var registry=CircuitBreakerRegistry.of(config);
        var breaker=registry.circuitBreaker("courses");
        var service=new StudentService(mock(StudentRepository.class),courses,mock(Outbox.class),registry);
        when(courses.catalogue()).thenThrow(mock(FeignException.class)).thenThrow(mock(FeignException.class))
            .thenReturn(java.util.List.of());
        for(int attempt=0;attempt<3;attempt++) {
            assertEquals(503,assertThrows(ResponseStatusException.class,service::catalogue).getStatusCode().value());
        }
        assertEquals(CircuitBreaker.State.OPEN,breaker.getState());
        verify(courses,times(2)).catalogue();
        breaker.transitionToHalfOpenState();
        assertEquals(CircuitBreaker.State.HALF_OPEN,breaker.getState());
        service.catalogue();service.catalogue();
        assertEquals(CircuitBreaker.State.CLOSED,breaker.getState());
    }
}
