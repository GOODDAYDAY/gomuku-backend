package com.goody.nus.se.gomoku.gomoku.service.impl;

import com.goody.nus.se.gomoku.gomoku.model.dao.GameRoomMapper;
import com.goody.nus.se.gomoku.gomoku.model.dao.customer.CustomerGameRoomMapper;
import com.goody.nus.se.gomoku.gomoku.model.dto.GameRoomDTO;
import com.goody.nus.se.gomoku.gomoku.model.entity.GameRoom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link GameRoomServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class GameRoomServiceImplTest {

    @Mock
    private GameRoomMapper gameRoomMapper;

    @Mock
    private CustomerGameRoomMapper customerGameRoomMapper;

    @InjectMocks
    private GameRoomServiceImpl gameRoomService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        GameRoomDTO dto = GameRoomDTO.builder()
                .roomCode("123456")
                .status((byte) 1)
                .build();

        when(gameRoomMapper.insertSelective(any(GameRoom.class))).thenAnswer(invocation -> {
            GameRoom entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = gameRoomService.save(dto);

        // Then
        assertNotNull(result);
        verify(gameRoomMapper, times(1)).insertSelective(any(GameRoom.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = gameRoomService.save(null);

        // Then
        assertNull(result);
        verify(gameRoomMapper, never()).insertSelective(any());
    }

    @Test
    void saveBatch_withValidList_shouldInsertAll() {
        // Given
        List<GameRoomDTO> dtoList = Arrays.asList(
                GameRoomDTO.builder().roomCode("111111").build(),
                GameRoomDTO.builder().roomCode("222222").build()
        );

        when(gameRoomMapper.insertMultiple(anyList())).thenReturn(2);

        // When
        int result = gameRoomService.saveBatch(dtoList);

        // Then
        assertEquals(2, result);
        verify(gameRoomMapper, times(1)).insertMultiple(anyList());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        GameRoomDTO dto = GameRoomDTO.builder()
                .id(123L)
                .roomCode("123456")
                .status((byte) 2)
                .build();

        when(gameRoomMapper.updateByPrimaryKeySelective(any(GameRoom.class))).thenReturn(1);

        // When
        int result = gameRoomService.update(dto);

        // Then
        assertEquals(1, result);
        verify(gameRoomMapper, times(1)).updateByPrimaryKeySelective(any(GameRoom.class));
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(gameRoomMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = gameRoomService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(gameRoomMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        GameRoom entity = new GameRoom();
        entity.setId(id);
        entity.setRoomCode("123456");

        when(gameRoomMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        GameRoomDTO result = gameRoomService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(gameRoomMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        GameRoomDTO result = gameRoomService.findById(null);

        // Then
        assertNull(result);
        verify(gameRoomMapper, never()).selectByPrimaryKey(any());
    }
}
