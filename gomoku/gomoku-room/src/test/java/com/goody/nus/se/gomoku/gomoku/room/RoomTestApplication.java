package com.goody.nus.se.gomoku.gomoku.room;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.goody.nus.se.gomoku.gomoku.room",
        "com.goody.nus.se.gomoku.redis",
        "com.goody.nus.se.gomoku.gomoku.model.dao.room"
})
public class RoomTestApplication {
}
