package org.flexitech.projects.ecommerce.website.controllers.error;

import java.util.Date;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class WebsiteErrorController implements ErrorController {

    @GetMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        String path = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int statusCode = status != null ? Integer.parseInt(status.toString()) : 500;
        
        model.addAttribute("status", statusCode);
        model.addAttribute("error", getHttpStatusReason(statusCode));
        model.addAttribute("message", (message != null && !message.toString().isEmpty()) ? message.toString() : "The page you are looking for does not exist.");
        model.addAttribute("timestamp", new Date());
        model.addAttribute("path", path);

        model.addAttribute("customerArea",
                path != null && path.contains("/customer/"));

        return "error"; 
    }

    private String getHttpStatusReason(int status) {
        return switch (status) {
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            default -> "Unexpected Error";
        };
    }
}