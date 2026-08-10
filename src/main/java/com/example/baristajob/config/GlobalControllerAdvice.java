package com.example.baristajob.config;

import com.example.baristajob.dto.response.ErrorResponse;
import com.example.baristajob.exceptions.BaristaNotFoundException;
import com.example.baristajob.exceptions.DuplicateBaristaException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MVC-pagina's en de REST API (/api/**) worden sinds kort door dezelfde controllerklassen
 * bediend (bv. VestigingController heeft zowel "/vestiging" als "/api/vestigingen"), dus kan
 * niet meer op basis van het controller-package onderscheiden worden welk soort foutrespons
 * nodig is. We kijken daarom naar het pad zelf: /api/** krijgt JSON, de rest krijgt de
 * gewone HTML-foutpagina (via response.sendError, net als voorheen).
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("username")
    public String populateUsername(Authentication authentication) {
        return authentication == null ? "" : authentication.getName();
    }

    @ExceptionHandler(ResponseStatusException.class)
    @ResponseBody
    public Object handleResponseStatus(ResponseStatusException ex, HttpServletRequest request,
                                        HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(ex.getStatusCode().value());
            return ProblemDetail.forStatusAndDetail(ex.getStatusCode(), ex.getReason());
        }
        response.sendError(ex.getStatusCode().value(), ex.getReason());
        return null;
    }

    // Enkel de REST-methodes gebruiken @Valid @RequestBody zonder BindingResult erna; de
    // MVC-formulieren vangen validatiefouten altijd al af via BindingResult in de controller
    // zelf, dus deze exception komt in de praktijk nooit via een MVC-pad binnen.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail handleValidatie(MethodArgumentNotValidException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validatie mislukt");
        Map<String, String> fouten = new LinkedHashMap<>();
        for (FieldError fout : ex.getBindingResult().getFieldErrors()) {
            fouten.put(fout.getField(), fout.getDefaultMessage());
        }
        detail.setProperty("fouten", fouten);
        return detail;
    }

    @ExceptionHandler(BaristaNotFoundException.class)
    @ResponseBody
    public Object baristaNotFoundHandler(BaristaNotFoundException ex, HttpServletRequest request,
                                          HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return new ErrorResponse(404, ex.getMessage(), LocalDateTime.now().toString());
        }
        response.sendError(HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
        return null;
    }

    @ExceptionHandler(DuplicateBaristaException.class)
    @ResponseBody
    public Object duplicateBaristaHandler(DuplicateBaristaException ex, HttpServletRequest request,
                                           HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            return new ErrorResponse(409, ex.getMessage(), LocalDateTime.now().toString());
        }
        response.sendError(HttpServletResponse.SC_CONFLICT, ex.getMessage());
        return null;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }
}
