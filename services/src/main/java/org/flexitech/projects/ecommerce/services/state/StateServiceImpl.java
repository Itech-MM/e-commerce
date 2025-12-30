package org.flexitech.projects.ecommerce.services.state;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class StateServiceImpl implements StateService {
	private final StateRepository stateRepository;
	private final AuthenticationService authenticationService;

	public StateServiceImpl(StateRepository stateRepository, AuthenticationService authenticationService) {
		super();
		this.stateRepository = stateRepository;
		this.authenticationService = authenticationService;
	}

	@Override
	public StateDTO manageState(StateDTO dto) throws Exception {
		State state = null;
		User loggedUser = authenticationService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(dto.getId())) {
			state = stateRepository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("State doesn't exist!"));
			state.setUpdatedBy(loggedUser);
			state.setUpdatedTime(current);
		} else {
			state = new State();
			state.setCreatedBy(loggedUser);
			state.setCreatedTime(current);
		}

		state.setName(dto.getName());
		state.setNameMM(dto.getNameMM());
		state.setCode(dto.getCode());
		state.setNrcCode(dto.getNrcCode());
		state.setStatus(dto.getStatus());
		state = this.stateRepository.save(state);
		
		State savedState= this.stateRepository.save(state);
		return mapToDto(savedState);
	}

	private StateDTO mapToDto(State state) {
		StateDTO dto = new StateDTO();
		  dto.setId(state.getId());
		dto.setName(state.getName());
		dto.setNameMM(state.getNameMM());
		dto.setCode(state.getCode());
		dto.setNrcCode(state.getNrcCode());
		dto.setStatus(state.getStatus());
		return dto;
	}

	@Override
	public StateDTO getStateById(Long id) throws Exception {
		State state = this.stateRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("state doesn't exist!"));
		return mapToDto(state);
	}

	@Override
	public boolean deleteState(Long id) throws Exception {
		State state = this.stateRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("state doesn't exist!"));
		this.stateRepository.delete(state);
		return false;
	}

	@Override
	public List<StateDTO> getStateByStatus(Integer status) {
		return Optional.ofNullable(stateRepository.findByStatusOrNull(status)).orElse(Collections.emptyList()).stream()
				.map(this::mapToDto).collect(Collectors.toList());
		
		
	}

}
