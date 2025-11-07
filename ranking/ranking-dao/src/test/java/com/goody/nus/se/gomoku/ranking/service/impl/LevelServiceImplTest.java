package com.goody.nus.se.gomoku.ranking.service.impl;

import com.goody.nus.se.gomoku.ranking.model.dao.LevelMapper;
import com.goody.nus.se.gomoku.ranking.model.dao.customer.CustomerLevelMapper;
import com.goody.nus.se.gomoku.ranking.model.dto.LevelDTO;
import com.goody.nus.se.gomoku.ranking.model.entity.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link LevelServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class LevelServiceImplTest {

    @Mock
    private LevelMapper levelMapper;

    @Mock
    private CustomerLevelMapper customerLevelMapper;

    @InjectMocks
    private LevelServiceImpl levelService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        LevelDTO dto = LevelDTO.builder()
                .build();

        when(levelMapper.insertSelective(any(Level.class))).thenAnswer(invocation -> {
            Level entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = levelService.save(dto);

        // Then
        assertNotNull(result);
        verify(levelMapper, times(1)).insertSelective(any(Level.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = levelService.save(null);

        // Then
        assertNull(result);
        verify(levelMapper, never()).insertSelective(any());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        LevelDTO dto = LevelDTO.builder()
                .id(123L)
                .build();

        when(levelMapper.updateByPrimaryKeySelective(any(Level.class))).thenReturn(1);

        // When
        int result = levelService.update(dto);

        // Then
        assertEquals(1, result);
        verify(levelMapper, times(1)).updateByPrimaryKeySelective(any(Level.class));
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(levelMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = levelService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(levelMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        Level entity = new Level();
        entity.setId(id);

        when(levelMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        LevelDTO result = levelService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(levelMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        LevelDTO result = levelService.findById(null);

        // Then
        assertNull(result);
        verify(levelMapper, never()).selectByPrimaryKey(any());
    }
}
