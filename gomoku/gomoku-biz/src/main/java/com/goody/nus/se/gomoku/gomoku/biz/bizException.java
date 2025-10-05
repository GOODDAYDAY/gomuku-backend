package com.goody.nus.se.gomoku.gomoku.biz;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class bizException extends RuntimeException{
    private String code;
    private String message;
    private String data;
}
