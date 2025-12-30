package org.flexitech.projects.ecommerce.services.state;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.state.StateDTO;

public interface StateService {
	StateDTO manageState(StateDTO dto) throws Exception;
	
	StateDTO getStateById(Long id) throws Exception;
	
	List<StateDTO> getStateByStatus(Integer status) throws Exception;

	boolean deleteState(Long id) throws Exception;

}
