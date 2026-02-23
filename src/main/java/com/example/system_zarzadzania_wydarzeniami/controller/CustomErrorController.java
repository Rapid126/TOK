package com.example.system_zarzadzania_wydarzeniami.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Kontroler obsługujący błędy HTTP.
 * W przypadku wystąpienia błędu przekierowuje użytkownika na stronę logowania.
 */
@Controller
public class CustomErrorController implements ErrorController {

    /**
     * Metoda obsługująca ścieżkę "/error".
     * Przekierowuje na stronę login.html znajdującą się w katalogu static.
     */
    @RequestMapping("/error")
    public String handleError() {
        return "redirect:/login.html";
    }
}
