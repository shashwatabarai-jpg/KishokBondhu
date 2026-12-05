package com.krishokbondhu.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** ছবি খুব বড় হলে error পেজের বদলে বাজার পেজে ফিরিয়ে বার্তা দেখায়। */
@ControllerAdvice
public class UploadErrorAdvice {
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooBig() {
        return "redirect:/market?error=imageSize";
    }
}
