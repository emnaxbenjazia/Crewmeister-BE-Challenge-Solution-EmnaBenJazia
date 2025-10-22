package com.crewmeister.cmcodingchallenge.exception;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Controller
public class CustomErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping("/error")
    public ResponseEntity<ApiError> handleError(HttpServletRequest request, WebRequest webRequest) {
        Map<String, Object> attrs = errorAttributes.getErrorAttributes(webRequest, ErrorAttributeOptions.defaults());
        int status = (int) attrs.getOrDefault("status", 500);
        String error = (String) attrs.getOrDefault("error", "Error");
        String message;
        if (status == 404) {
            message = "The requested resource was not found. Try /currencies or /rates";
        } else if (status == 405) {
            message = "The HTTP method is not allowed on this endpoint.";
        } else {
            message = "An unexpected error occurred.";
        }
        String path = (String) attrs.getOrDefault("path", request.getRequestURI());

        ApiError apiError = new ApiError(status, error, message, path);
        return ResponseEntity.status(status).body(apiError);
    }

    public String getErrorPath() {
        return "/error";
    }
}
