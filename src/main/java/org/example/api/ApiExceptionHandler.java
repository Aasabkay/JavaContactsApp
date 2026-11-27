package org.example.api;

import org.example.io.CorruptedFileException;
import org.example.io.UnsupportedVersionException;
import org.example.service.DuplicateException;
import org.example.service.NotFoundException;
import org.example.service.ReadOnlyException;
import org.example.service.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final HttpStatusCode UNPROCESSABLE = HttpStatusCode.valueOf(422);

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "NOT_FOUND", "Контакт не найден", e.getMessage());
    }

    @ExceptionHandler(DuplicateException.class)
    public ProblemDetail duplicate(DuplicateException e) {
        return problem(HttpStatus.CONFLICT, "DUPLICATE", "Контакт уже существует", e.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    public ProblemDetail validation(ValidationException e) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                "Ошибка валидации", e.getMessage());
        problem.setProperty("errors", e.getErrors());
        return problem;
    }

    @ExceptionHandler(ReadOnlyException.class)
    public ProblemDetail readOnly(ReadOnlyException e) {
        return problem(UNPROCESSABLE, "READ_ONLY", "Контакт нельзя изменять", e.getMessage());
    }

    @ExceptionHandler(UnsupportedVersionException.class)
    public ProblemDetail versionTooNew(UnsupportedVersionException e) {
        return problem(UNPROCESSABLE, "VERSION_TOO_NEW", "Версия файла не поддерживается", e.getMessage());
    }

    @ExceptionHandler(CorruptedFileException.class)
    public ProblemDetail corrupted(CorruptedFileException e) {
        return problem(HttpStatus.BAD_REQUEST, "CORRUPTED_FILE", "Файл повреждён", e.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class,
            MultipartException.class})
    public ProblemDetail badRequest(Exception e) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Некорректный запрос", describe(e));
    }

    private static String describe(Exception e) {
        if (e instanceof MaxUploadSizeExceededException) {
            return "Файл слишком большой.";
        }
        if (e instanceof MultipartException) {
            return "Ожидалась отправка файла в формате multipart/form-data (поле «file»).";
        }
        if (e instanceof MissingServletRequestPartException) {
            return "Не передан файл (поле «file»).";
        }
        if (e instanceof MissingServletRequestParameterException missing) {
            return "Не указан параметр «" + missing.getParameterName() + "».";
        }
        return "Не удалось разобрать тело запроса: проверьте, что это корректный JSON.";
    }

    private static ProblemDetail problem(HttpStatusCode status, String code, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("code", code);
        return problem;
    }
}
