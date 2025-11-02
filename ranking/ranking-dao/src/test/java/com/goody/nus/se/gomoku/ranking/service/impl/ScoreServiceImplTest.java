package com.goody.nus.se.gomoku.ranking.service.impl;

import com.goody.nus.se.gomoku.ranking.model.dao.ScoreMapper;
import com.goody.nus.se.gomoku.ranking.model.dao.customer.CustomerScoreMapper;
import com.goody.nus.se.gomoku.ranking.model.dto.ScoreDTO;
import com.goody.nus.se.gomoku.ranking.model.entity.Score;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ScoreServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class ScoreServiceImplTest {

    @Mock
    private ScoreMapper scoreMapper;

    @Mock
    private CustomerScoreMapper customerScoreMapper;

    @InjectMocks
    private ScoreServiceImpl scoreService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_withValidDTO_shouldReturnId() {
        // Given
        ScoreDTO dto = ScoreDTO.builder()
                .userId(123L)
                .build();

        when(scoreMapper.insertSelective(any(Score.class))).thenAnswer(invocation -> {
            Score entity = invocation.getArgument(0);
            entity.setId(999L);
            return 1;
        });

        // When
        Long result = scoreService.save(dto);

        // Then
        assertNotNull(result);
        verify(scoreMapper, times(1)).insertSelective(any(Score.class));
    }

    @Test
    void save_withNullDTO_shouldReturnNull() {
        // When
        Long result = scoreService.save(null);

        // Then
        assertNull(result);
        verify(scoreMapper, never()).insertSelective(any());
    }

    @Test
    void saveBatch_withValidList_shouldInsertAll() {
        // Given
        List<ScoreDTO> dtoList = Arrays.asList(
                ScoreDTO.builder().userId(1L).build(),
                ScoreDTO.builder().userId(2L).build()
        );

        when(scoreMapper.insertMultiple(anyList())).thenReturn(2);

        // When
        int result = scoreService.saveBatch(dtoList);

        // Then
        assertEquals(2, result);
        verify(scoreMapper, times(1)).insertMultiple(anyList());
    }

    @Test
    void saveBatch_withEmptyList_shouldReturnZero() {
        // When
        int result = scoreService.saveBatch(Collections.emptyList());

        // Then
        assertEquals(0, result);
        verify(scoreMapper, never()).insertMultiple(anyList());
    }

    @Test
    void update_withValidDTO_shouldReturnOne() {
        // Given
        ScoreDTO dto = ScoreDTO.builder()
                .id(123L)
                .userId(456L)
                .build();

        when(scoreMapper.updateByPrimaryKeySelective(any(Score.class))).thenReturn(1);

        // When
        int result = scoreService.update(dto);

        // Then
        assertEquals(1, result);
        verify(scoreMapper, times(1)).updateByPrimaryKeySelective(any(Score.class));
    }

    @Test
    void update_withNullDTO_shouldReturnZero() {
        // When
        int result = scoreService.update(null);

        // Then
        assertEquals(0, result);
        verify(scoreMapper, never()).updateByPrimaryKeySelective(any());
    }

    @Test
    void deleteById_withValidId_shouldReturnOne() {
        // Given
        Long id = 123L;
        when(scoreMapper.deleteByPrimaryKey(id)).thenReturn(1);

        // When
        int result = scoreService.deleteById(id);

        // Then
        assertEquals(1, result);
        verify(scoreMapper, times(1)).deleteByPrimaryKey(id);
    }

    @Test
    void deleteById_withNullId_shouldReturnZero() {
        // When
        int result = scoreService.deleteById(null);

        // Then
        assertEquals(0, result);
        verify(scoreMapper, never()).deleteByPrimaryKey(any());
    }

    @Test
    void findById_withExistingId_shouldReturnDTO() {
        // Given
        Long id = 123L;
        Score entity = new Score();
        entity.setId(id);
        entity.setUserId(456L);

        when(scoreMapper.selectByPrimaryKey(id)).thenReturn(Optional.of(entity));

        // When
        ScoreDTO result = scoreService.findById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(scoreMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNonExistingId_shouldReturnNull() {
        // Given
        Long id = 999L;
        when(scoreMapper.selectByPrimaryKey(id)).thenReturn(Optional.empty());

        // When
        ScoreDTO result = scoreService.findById(id);

        // Then
        assertNull(result);
        verify(scoreMapper, times(1)).selectByPrimaryKey(id);
    }

    @Test
    void findById_withNullId_shouldReturnNull() {
        // When
        ScoreDTO result = scoreService.findById(null);

        // Then
        assertNull(result);
        verify(scoreMapper, never()).selectByPrimaryKey(any());
    }
}
