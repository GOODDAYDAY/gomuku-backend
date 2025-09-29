package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.api.reponse.DeleteMeLaterResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.DeleteMeLaterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO
 *
 * @author Goody
 * @version 1.0, 2023/5/12
 * @since 1.0.0
 */
@RestController
@RequestMapping("/delete-me-later")
@RequiredArgsConstructor
public class DeleteMeLaterController {

    @PostMapping("/delete-me")
    public DeleteMeLaterResponse query1(@RequestBody DeleteMeLaterRequest form) {
        return new DeleteMeLaterResponse(form.getIdOkay());
    }
}
