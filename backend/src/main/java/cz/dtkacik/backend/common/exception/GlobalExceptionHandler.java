package cz.dtkacik.backend.common.exception;

import cz.dtkacik.backend.common.dto.ApiError;
import cz.dtkacik.backend.feature.reservation.exception.ReservationConflictException;
import cz.dtkacik.backend.feature.reservation.exception.ReservationNotFoundException;
import cz.dtkacik.backend.feature.room.exception.LocationNotFoundException;
import cz.dtkacik.backend.feature.room.exception.RoomNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RoomNotFoundException.class)
    public ResponseEntity<ApiError> handleRoomNotFound(RoomNotFoundException ex,
                                                       HttpServletRequest request) {

        Map<String, Object> details = Map.of(
                "roomId", ex.getRoomId()
        );

        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request,
                details
        );
    }

    @ExceptionHandler(LocationNotFoundException.class)
    public ResponseEntity<ApiError> handleLocationNotFound(LocationNotFoundException ex,
                                                           HttpServletRequest request) {

        Map<String, Object> details = Map.of(
                "locationId", ex.getLocationId()
        );

        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request,
                details
        );
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<ApiError> handleReservationNotFound(ReservationNotFoundException ex,
                                                              HttpServletRequest request) {
        Map<String, Object> details = Map.of(
                "reservationId", ex.getId()
        );

        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request,
                details
        );
    }

    @ExceptionHandler(ReservationConflictException.class)
    public ResponseEntity<ApiError> handleReservationConflict(ReservationConflictException ex,
                                                              HttpServletRequest request) {

        Map<String, Object> details = Map.of(
                "roomId", ex.getRoomId(),
                "from", ex.getFrom().toString(),
                "to", ex.getTo().toString()
        );

        return buildError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request,
                details
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                 HttpServletRequest request) {

        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> Optional.ofNullable(fe.getDefaultMessage())
                                .orElse("Invalid value"),
                        (msg1, msg2) -> msg1
                ));

        Map<String, Object> details = Map.of(
                "fieldErrors", fieldErrors
        );

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request,
                details
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex,
                                                          HttpServletRequest request) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request,
                Map.of()
        );
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiError> handleOptimisticLock(
            ObjectOptimisticLockingFailureException ex,
            HttpServletRequest request
    ) {

        Map<String, Object> details = Map.of(
                "entity", ex.getPersistentClass() != null
                        ? ex.getPersistentClass().getSimpleName()
                        : "Unknown",
                "identifier", ex.getIdentifier()
        );

        return buildError(
                HttpStatus.CONFLICT,
                "Entity was modified by another transaction. Please reload and try again.",
                request,
                details
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex,
                                                     HttpServletRequest request) {
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected error occurred",
                request,
                Map.of("exception", ex.getClass().getSimpleName())
        );
    }

    private ResponseEntity<ApiError> buildError(HttpStatus status,
                                                String message,
                                                HttpServletRequest request,
                                                Map<String, Object> details) {

        ApiError body = new ApiError(
                Instant.now(),
                status.value(),
                status.name(),
                message,
                request.getRequestURI(),
                details
        );

        return ResponseEntity.status(status).body(body);
    }
}
