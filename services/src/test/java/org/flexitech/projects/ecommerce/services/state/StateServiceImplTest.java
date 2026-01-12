package org.flexitech.projects.ecommerce.services.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class StateServiceImplTest {
    
    @Mock
    private StateRepository stateRepository;
    
    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private StateServiceImpl stateService;
    
    private User user;
    private State state;
    private StateDTO stateDTO;
    
    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("admin");
        
        state = new State();
        state.setId(1L);
        state.setName("Yangon");
        state.setNameMM("ရန်ကုန်");
        state.setCode("YGN");
        state.setNrcCode("14");
        state.setStatus(1);
        state.setCreatedBy(user);
        state.setCreatedTime(new Date());
        
        stateDTO = new StateDTO(state);
    }
    
    @Test
    void testManageState_CreateNew_ShouldReturnDTO() throws Exception {
        // Arrange
        StateDTO inputState = new StateDTO();
        inputState.setName("Yangon");
        inputState.setNameMM("ရန်ကုန်");
        inputState.setCode("YGN");
        inputState.setNrcCode("14");
        inputState.setStatus(1);
        
        State savedState = new State();
        savedState.setId(1L);
        savedState.setName("Yangon");
        savedState.setNameMM("ရန်ကုန်");
        savedState.setCode("YGN");
        savedState.setNrcCode("14");
        savedState.setStatus(1);
        
        when(authenticationService.getLoggedInUser()).thenReturn(user);
        when(stateRepository.save(any(State.class))).thenReturn(savedState);
        
        // Act
        StateDTO resultDTO = stateService.manageState(inputState);
        
        // Assert
        assertNotNull(resultDTO);
        assertEquals(1L, resultDTO.getId());
        assertEquals("Yangon", resultDTO.getName());
        assertEquals("ရန်ကုန်", resultDTO.getNameMM());
        assertEquals("YGN", resultDTO.getCode());
        assertEquals("14", resultDTO.getNrcCode());
        assertEquals(1, resultDTO.getStatus());
        
        verify(authenticationService).getLoggedInUser();
        verify(stateRepository).save(any(State.class));
    }
    
    @Test
    void testManageState_UpdateExisting_ShouldReturnDTO() throws Exception {
        // Arrange
        StateDTO inputState = new StateDTO();
        inputState.setId(1L);
        inputState.setName("Yangon Updated");
        inputState.setNameMM("ရန်ကုန် (အသစ်)");
        inputState.setCode("YGN");
        inputState.setNrcCode("14");
        inputState.setStatus(2);
        
        State existingState = new State();
        existingState.setId(1L);
        existingState.setName("Yangon");
        existingState.setNameMM("ရန်ကုန်");
        existingState.setCode("YGN");
        existingState.setNrcCode("14");
        existingState.setStatus(1);
        existingState.setCreatedBy(user);
        existingState.setCreatedTime(new Date());
        
        State updatedState = new State();
        updatedState.setId(1L);
        updatedState.setName("Yangon Updated");
        updatedState.setNameMM("ရန်ကုန် (အသစ်)");
        updatedState.setCode("YGN");
        updatedState.setNrcCode("14");
        updatedState.setStatus(2);
        updatedState.setCreatedBy(user);
        updatedState.setCreatedTime(existingState.getCreatedTime());
        updatedState.setUpdatedBy(user);
        updatedState.setUpdatedTime(new Date());
        
        when(authenticationService.getLoggedInUser()).thenReturn(user);
        when(stateRepository.findById(1L)).thenReturn(Optional.of(existingState));
        when(stateRepository.save(any(State.class))).thenReturn(updatedState);
        
        // Act
        StateDTO resultDTO = stateService.manageState(inputState);
        
        // Assert
        assertNotNull(resultDTO);
        assertEquals(1L, resultDTO.getId());
        assertEquals("Yangon Updated", resultDTO.getName());
        assertEquals("ရန်ကုန် (အသစ်)", resultDTO.getNameMM());
        assertEquals("YGN", resultDTO.getCode());
        assertEquals("14", resultDTO.getNrcCode());
        assertEquals(2, resultDTO.getStatus());
        
        verify(authenticationService).getLoggedInUser();
        verify(stateRepository).findById(1L);
        verify(stateRepository).save(any(State.class));
    }
    
    @Test
    void testManageState_UpdateNonExistent_ShouldThrowException() {
        // Arrange
        StateDTO inputState = new StateDTO();
        inputState.setId(999L);
        inputState.setName("Non-existent");
        
        when(stateRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            stateService.manageState(inputState);
        });
        
        verify(stateRepository).findById(999L);
        verify(stateRepository, never()).save(any(State.class));
    }
    
    @Test
    void testGetStateById_WithSuccess() throws Exception {
        // Arrange
        Long stateId = 1L;
        when(stateRepository.findById(stateId)).thenReturn(Optional.of(state));
        
        // Act
        StateDTO resultDTO = stateService.getStateById(stateId);
        
        // Assert
        assertNotNull(resultDTO);
        assertEquals(1L, resultDTO.getId());
        assertEquals("Yangon", resultDTO.getName());
        assertEquals("ရန်ကုန်", resultDTO.getNameMM());
        assertEquals("YGN", resultDTO.getCode());
        assertEquals("14", resultDTO.getNrcCode());
        assertEquals(1, resultDTO.getStatus());
        
        verify(stateRepository).findById(stateId);
    }
    
    @Test
    void testGetStateById_NotFound_ShouldThrowException() {
        // Arrange
        Long stateId = 999L;
        when(stateRepository.findById(stateId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            stateService.getStateById(stateId);
        });
        
        verify(stateRepository).findById(stateId);
    }
    
    @Test
    void testDeleteState_WithSuccess() throws Exception {
        // Arrange
        Long stateId = 1L;
        when(stateRepository.findById(stateId)).thenReturn(Optional.of(state));
        
        // Act
        boolean result = stateService.deleteState(stateId);
        
        assertEquals(true, result);
        
        verify(stateRepository).findById(stateId);
        verify(stateRepository).delete(state);
    }
    
    @Test
    void testDeleteState_NotFound_ShouldThrowException() {
        // Arrange
        Long stateId = 999L;
        when(stateRepository.findById(stateId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            stateService.deleteState(stateId);
        });
        
        verify(stateRepository).findById(stateId);
        verify(stateRepository, never()).delete(any(State.class));
    }
    
    @Test
    void testGetStateByStatus_WithResults() throws Exception {
        // Arrange
        Integer status = 1;
        State state2 = new State();
        state2.setId(2L);
        state2.setName("Mandalay");
        state2.setNameMM("မန္တလေး");
        state2.setCode("MDY");
        state2.setNrcCode("12");
        state2.setStatus(1);
        
        List<State> stateList = Arrays.asList(state, state2);
        when(stateRepository.findByStatusOrNull(status)).thenReturn(stateList);
        
        // Act
        List<StateDTO> resultList = stateService.getStateByStatus(status);
        
        // Assert
        assertNotNull(resultList);
        assertEquals(2, resultList.size());
        assertEquals("Yangon", resultList.get(0).getName());
        assertEquals("Mandalay", resultList.get(1).getName());
        
        verify(stateRepository).findByStatusOrNull(status);
    }
    
    @Test
    void testGetStateByStatus_NoResults_ShouldReturnEmptyList() throws Exception {
        // Arrange
        Integer status = 2;
        when(stateRepository.findByStatusOrNull(status)).thenReturn(Collections.emptyList());
        
        // Act
        List<StateDTO> resultList = stateService.getStateByStatus(status);
        
        // Assert
        assertNotNull(resultList);
        assertTrue(resultList.isEmpty());
        
        verify(stateRepository).findByStatusOrNull(status);
    }
    
    @Test
    void testGetStateByStatus_NullStatus_ShouldReturnAll() throws Exception {
        // Arrange
        Integer status = null;
        List<State> stateList = Arrays.asList(state);
        when(stateRepository.findByStatusOrNull(status)).thenReturn(stateList);
        
        // Act
        List<StateDTO> resultList = stateService.getStateByStatus(status);
        
        // Assert
        assertNotNull(resultList);
        assertEquals(1, resultList.size());
        
        verify(stateRepository).findByStatusOrNull(status);
    }
}