package in.kajalCoder.taskflow.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

//Controllers ke exceptions ko centrally handle karta hai.
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TaskNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleTaskNotFound(
            TaskNotFoundException exception,
            Model model) {
        model.addAttribute("errorMessage", exception.getMessage());

        return "error/404";
    }

    // missing required fields ke liye handle karta hai.
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResourceNotFound(
            NoResourceFoundException exception,
            Model model) {

        logger.debug("Requested resource not found: {}", exception.getResourcePath());

        model.addAttribute("errorMessage",
                "The requested resource was not found.");
        return "error/404";

    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpectedException(Exception exception, Model model) {

        logger.error("Unexpected error occurred while processing the request",
                exception);

        model.addAttribute(
                "errorMessage",
                "Something went wrong. Please try again later.");

        return "error/500";
    }

}
