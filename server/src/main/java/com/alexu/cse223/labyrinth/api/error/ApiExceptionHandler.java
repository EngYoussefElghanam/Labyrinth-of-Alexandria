package com.alexu.cse223.labyrinth.api.error;

import com.alexu.cse223.labyrinth.api.dto.ApiErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Converts application errors into a consistent JSON response body. */
@RestControllerAdvice
public class ApiExceptionHandler {
    /** Creates the exception-to-HTTP response handler. */
    public ApiExceptionHandler() {}

    /** Converts invalid input and rejected moves to a 400 response.
     * @param error exception raised while handling the request
     * @return JSON error response with status 400
     */
    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalMoveException.class,
        InvalidMazeException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ApiErrorDto> badRequest(Exception error) {
        return response(HttpStatus.BAD_REQUEST, "BAD_REQUEST", error.getMessage());
    }

    /** Converts a missing game to a 404 response.
     * @param error missing-game exception
     * @return JSON error response with status 404
     */
    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<ApiErrorDto> notFound(GameNotFoundException error) {
        return response(HttpStatus.NOT_FOUND, "GAME_NOT_FOUND", error.getMessage());
    }

    /** Converts a missing maze to a 404 response.
     * @param error missing-maze exception
     * @return JSON error response with status 404
     */
    @ExceptionHandler(MazeNotFoundException.class)
    public ResponseEntity<ApiErrorDto> mazeNotFound(MazeNotFoundException error) {
        return response(HttpStatus.NOT_FOUND, "MAZE_NOT_FOUND", error.getMessage());
    }

    /** Converts a move after game completion to a 409 response.
     * @param error finished-game exception
     * @return JSON error response with status 409
     */
    @ExceptionHandler(GameAlreadyFinishedException.class)
    public ResponseEntity<ApiErrorDto> conflict(GameAlreadyFinishedException error) {
        return response(HttpStatus.CONFLICT, "GAME_FINISHED", error.getMessage());
    }

    private ResponseEntity<ApiErrorDto> response(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(new ApiErrorDto(code, message == null ? status.getReasonPhrase() : message));
    }
}
