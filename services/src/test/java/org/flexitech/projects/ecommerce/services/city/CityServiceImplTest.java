package org.flexitech.projects.ecommerce.services.city;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.city.CitySearchDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.city.CityRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

@ExtendWith(MockitoExtension.class)
public class CityServiceImplTest {

	@Mock
	private CityRepository cityRepository;

	@Mock
	private StateRepository stateRepository;

	@Mock
	private AuthenticationService authenticationService;

	@InjectMocks
	private CityServiceImpl cityService;

	private User user;
	private State state;
	private StateDTO stateDTO;
	private City city;
	private CityDTO cityDTO;

	@BeforeEach
	void setUp() {
		// Setup User
		user = new User();
		user.setId(1L);
		user.setName("admin");

		// Setup State
		state = new State();
		state.setId(1L);
		state.setName("Yangon");
		state.setNameMM("ရန်ကုန်");
		state.setCode("YGN");
		state.setNrcCode("14");
		state.setStatus(1);

		// Setup StateDTO
		stateDTO = new StateDTO();
		stateDTO.setId(1L);
		stateDTO.setName("Yangon");
		stateDTO.setNameMM("ရန်ကုန်");
		stateDTO.setCode("YGN");
		stateDTO.setNrcCode("14");
		stateDTO.setStatus(1);

		// Setup City
		city = new City();
		city.setId(1L);
		city.setName("Yangon");
		city.setNameMm("ရန်ကုန်");
		city.setCode("YGN01");
		city.setStatus(1);
		city.setState(state);
		city.setCreatedBy(user);
		city.setCreatedTime(new Date());

		// Setup CityDTO
		cityDTO = new CityDTO();
		cityDTO.setId(1L);
		cityDTO.setName("Yangon");
		cityDTO.setNameMm("ရန်ကုန်");
		cityDTO.setCode("YGN01");
		cityDTO.setStatus(1);
		cityDTO.setState(stateDTO);
	}

	@Test
	void testGetCityById_Success() throws Exception {
		// Arrange
		Long cityId = 1L;
		when(cityRepository.findById(cityId)).thenReturn(Optional.of(city));

		// Act
		CityDTO result = cityService.getCityById(cityId);
		
		// Assert
		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Yangon", result.getName());
		assertEquals("ရန်ကုန်", result.getNameMm());
		assertEquals("YGN01", result.getCode());
		assertEquals(1, result.getStatus());
		assertNotNull(result.getState());
		assertEquals(1L, result.getState().getId());
		assertEquals("Yangon", result.getState().getName());
		
		// verify
		verify(cityRepository, times(1)).findById(cityId);
	}

	@Test
	void testGetCityById_NotFound() {
		// Arrange
		Long cityId = 999L;
		when(cityRepository.findById(cityId)).thenReturn(Optional.empty());

		// Act & Assert
		Exception exception = assertThrows(Exception.class, () -> {
			cityService.getCityById(cityId);
		});

		assertEquals("City not found with id: " + cityId, exception.getMessage());
		verify(cityRepository, times(1)).findById(cityId);
	}

	@Test
	void testValidateCityDTO_DuplicateName() {
		// Arrange
		CityDTO dto = new CityDTO();
		dto.setId(null); // New city
		dto.setName("Yangon");
		dto.setNameMm("ရန်ကုန်");
		dto.setCode("YGN01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "cityDTO");

		when(cityRepository.existsByNameIgnoringId("Yangon", null)).thenReturn(true);

		// Act
		cityService.validateCityDTO(dto, bindingResult);

		// Assert
		assertTrue(bindingResult.hasErrors());
		assertTrue(bindingResult.hasFieldErrors("name"));
		assertEquals("Unique.cityDTO.name", bindingResult.getFieldError("name").getCode());

		verify(cityRepository, times(1)).existsByNameIgnoringId("Yangon", null);
	}

	@Test
	void testValidateCityDTO_DuplicateNameMm() {
		// Arrange
		CityDTO dto = new CityDTO();
		dto.setId(1L); // Existing city
		dto.setName("Yangon");
		dto.setNameMm("ရန်ကုန်");
		dto.setCode("YGN01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "cityDTO");

		when(cityRepository.existsByNameMmIgnoringId("ရန်ကုန်", 1L)).thenReturn(true);

		// Act
		cityService.validateCityDTO(dto, bindingResult);

		// Assert
		assertTrue(bindingResult.hasErrors());
		assertTrue(bindingResult.hasFieldErrors("nameMm"));
		assertEquals("Unique.cityDTO.nameMm", bindingResult.getFieldError("nameMm").getCode());

		verify(cityRepository, times(1)).existsByNameMmIgnoringId("ရန်ကုန်", 1L);
	}

	@Test
	void testValidateCityDTO_DuplicateCode() {
		// Arrange
		CityDTO dto = new CityDTO();
		dto.setId(1L);
		dto.setName("Yangon");
		dto.setNameMm("ရန်ကုန်");
		dto.setCode("YGN01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "cityDTO");

		when(cityRepository.existsByCodeIgnoringId("YGN01", 1L)).thenReturn(true);

		// Act
		cityService.validateCityDTO(dto, bindingResult);

		// Assert
		assertTrue(bindingResult.hasErrors());
		assertTrue(bindingResult.hasFieldErrors("code"));
		assertEquals("Unique.cityDTO.code", bindingResult.getFieldError("code").getCode());

		verify(cityRepository, times(1)).existsByCodeIgnoringId("YGN01", 1L);
	}

	@Test
	void testValidateCityDTO_NoDuplicates() {
		// Arrange
		CityDTO dto = new CityDTO();
		dto.setId(1L);
		dto.setName("Yangon");
		dto.setNameMm("ရန်ကုန်");
		dto.setCode("YGN01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "cityDTO");

		when(cityRepository.existsByNameIgnoringId("Yangon", 1L)).thenReturn(false);
		when(cityRepository.existsByNameMmIgnoringId("ရန်ကုန်", 1L)).thenReturn(false);
		when(cityRepository.existsByCodeIgnoringId("YGN01", 1L)).thenReturn(false);

		// Act
		cityService.validateCityDTO(dto, bindingResult);

		// Assert
		assertTrue(!bindingResult.hasErrors());

		verify(cityRepository, times(1)).existsByNameIgnoringId("Yangon", 1L);
		verify(cityRepository, times(1)).existsByNameMmIgnoringId("ရန်ကုန်", 1L);
		verify(cityRepository, times(1)).existsByCodeIgnoringId("YGN01", 1L);
	}

	@Test
	void testManageCity_CreateNew() throws Exception {
		// Arrange
		CityDTO inputDTO = new CityDTO();
		inputDTO.setName("Mandalay");
		inputDTO.setNameMm("မန္တလေး");
		inputDTO.setCode("MDY01");
		inputDTO.setStatus(1);
		inputDTO.setState(stateDTO);

		City savedCity = new City();
		savedCity.setId(2L);
		savedCity.setName("Mandalay");
		savedCity.setNameMm("မန္တလေး");
		savedCity.setCode("MDY01");
		savedCity.setStatus(1);
		savedCity.setState(state);
		savedCity.setCreatedBy(user);
		savedCity.setCreatedTime(new Date());

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(stateRepository.findById(1L)).thenReturn(Optional.of(state));
		when(cityRepository.save(any(City.class))).thenReturn(savedCity);

		// Act
		CityDTO result = cityService.manageCity(inputDTO);

		// Assert
		assertNotNull(result);
		assertEquals(2L, result.getId());
		assertEquals("Mandalay", result.getName());
		assertEquals("မန္တလေး", result.getNameMm());
		assertEquals("MDY01", result.getCode());
		assertEquals(1, result.getStatus());
		assertNotNull(result.getState());
		assertEquals(1L, result.getState().getId());

		verify(authenticationService, times(1)).getLoggedInUser();
		verify(stateRepository, times(1)).findById(1L);
		verify(cityRepository, times(1)).save(any(City.class));
		verify(cityRepository, never()).findById(anyLong());
	}

	@Test
	void testManageCity_UpdateExisting() throws Exception {
		// Arrange
		CityDTO inputDTO = new CityDTO();
		inputDTO.setId(1L);
		inputDTO.setName("Yangon Updated");
		inputDTO.setNameMm("ရန်ကုန် Updated");
		inputDTO.setCode("YGN01");
		inputDTO.setStatus(2);
		inputDTO.setState(stateDTO);

		City existingCity = new City();
		existingCity.setId(1L);
		existingCity.setName("Yangon");
		existingCity.setNameMm("ရန်ကုန်");
		existingCity.setCode("YGN01");
		existingCity.setStatus(1);
		existingCity.setState(state);
		existingCity.setCreatedBy(user);
		existingCity.setCreatedTime(new Date());

		City savedCity = new City();
		savedCity.setId(1L);
		savedCity.setName("Yangon Updated");
		savedCity.setNameMm("ရန်ကုန် Updated");
		savedCity.setCode("YGN01");
		savedCity.setStatus(2);
		savedCity.setState(state);
		savedCity.setCreatedBy(user);
		savedCity.setCreatedTime(existingCity.getCreatedTime());
		savedCity.setUpdatedBy(user);
		savedCity.setUpdatedTime(new Date());

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(cityRepository.findById(1L)).thenReturn(Optional.of(existingCity));
		when(stateRepository.findById(1L)).thenReturn(Optional.of(state));
		when(cityRepository.save(any(City.class))).thenReturn(savedCity);

		// Act
		CityDTO result = cityService.manageCity(inputDTO);

		// Assert
		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Yangon Updated", result.getName());
		assertEquals("ရန်ကုန် Updated", result.getNameMm());
		assertEquals("YGN01", result.getCode());
		assertEquals(2, result.getStatus());

		verify(authenticationService, times(1)).getLoggedInUser();
		verify(cityRepository, times(1)).findById(1L);
		verify(stateRepository, times(1)).findById(1L);
		verify(cityRepository, times(1)).save(any(City.class));
	}

	@Test
	void testManageCity_UpdateNonExistent() {
		// Arrange
		CityDTO inputDTO = new CityDTO();
		inputDTO.setId(999L);
		inputDTO.setName("Non-existent");

		when(cityRepository.findById(999L)).thenReturn(Optional.empty());

		// Act & Assert
		Exception exception = assertThrows(Exception.class, () -> {
			cityService.manageCity(inputDTO);
		});

		assertEquals("City doesn't exist with id: " + inputDTO.getId(), exception.getMessage());

		verify(cityRepository, times(1)).findById(999L);
		verify(cityRepository, never()).save(any(City.class));
	}

	@Test
	void testManageCity_StateNotFound() throws Exception {
		// Arrange
		CityDTO inputDTO = new CityDTO();
		inputDTO.setName("Mandalay");
		inputDTO.setNameMm("မန္တလေး");
		inputDTO.setCode("MDY01");
		inputDTO.setStatus(1);
		inputDTO.setState(stateDTO);

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(stateRepository.findById(1L)).thenReturn(Optional.empty());

		// Act & Assert
		Exception exception = assertThrows(Exception.class, () -> {
			cityService.manageCity(inputDTO);
		});

		assertEquals("State not found with id: " + stateDTO.getId(), exception.getMessage());

		verify(authenticationService, times(1)).getLoggedInUser();
		verify(stateRepository, times(1)).findById(1L);
		verify(cityRepository, never()).save(any(City.class));
	}

	@Test
	void testManageCity_NoState() throws Exception {
		// Arrange
		CityDTO inputDTO = new CityDTO();
		inputDTO.setName("Mandalay");
		inputDTO.setNameMm("မန္တလေး");
		inputDTO.setCode("MDY01");
		inputDTO.setStatus(1);
		// No state set

		City savedCity = new City();
		savedCity.setId(2L);
		savedCity.setName("Mandalay");
		savedCity.setNameMm("မန္တလေး");
		savedCity.setCode("MDY01");
		savedCity.setStatus(1);
		savedCity.setState(null);
		savedCity.setCreatedBy(user);
		savedCity.setCreatedTime(new Date());

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(cityRepository.save(any(City.class))).thenReturn(savedCity);

		// Act
		CityDTO result = cityService.manageCity(inputDTO);

		// Assert
		assertNotNull(result);
		assertEquals(2L, result.getId());
		assertEquals("Mandalay", result.getName());
		assertNull(result.getState());

		verify(authenticationService, times(1)).getLoggedInUser();
		verify(stateRepository, never()).findById(anyLong());
		verify(cityRepository, times(1)).save(any(City.class));
	}

	@Test
	void testSearchCity_Success() throws Exception {
		// Arrange
		CitySearchDTO searchDTO = new CitySearchDTO();
		searchDTO.setPageNo(1);
		searchDTO.setLimit(10);
		searchDTO.setName("Yangon");
		searchDTO.setStatus(1);

		Page<City> page = new PageImpl<>(Arrays.asList(city));
		Pageable pageable = PageRequest.of(0, 10, Sort.by("createdTime").descending());

		when(cityRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

		// Act
		SearchResultDTO<CityDTO> result = cityService.searchCity(searchDTO);

		// Assert
		assertNotNull(result);
		assertEquals(1, result.getPageNo());
		assertEquals(10, result.getLimit());
		assertEquals(1, result.getTotalRecords());
		assertEquals(1, result.getTotalPage());
		assertEquals(1, result.getPageCount());
		assertTrue(result.getResults().size() > 0);
		assertEquals("Yangon", result.getResults().get(0).getName());

		verify(cityRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
	}

	@Test
	void testSearchCity_DefaultPagination() throws Exception {
		// Arrange
		CitySearchDTO searchDTO = new CitySearchDTO();
		// No pagination set

		Page<City> page = new PageImpl<>(Collections.emptyList());

		when(cityRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

		// Act
		SearchResultDTO<CityDTO> result = cityService.searchCity(searchDTO);

		// Assert
		assertNotNull(result);
		assertEquals(1, result.getPageNo());
		verify(cityRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
	}

	@Test
	void testGetCityByStatus_WithResults() throws Exception {
		// Arrange
		Integer status = 1;
		City city2 = new City();
		city2.setId(2L);
		city2.setName("Mandalay");
		city2.setNameMm("မန္တလေး");
		city2.setCode("MDY01");
		city2.setStatus(1);
		city2.setState(state);

		List<City> cityList = Arrays.asList(city, city2);

		when(cityRepository.findByStatusOrNull(status)).thenReturn(cityList);

		// Act
		List<CityDTO> result = cityService.getCityByStatus(status);

		// Assert
		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals("Yangon", result.get(0).getName());
		assertEquals("Mandalay", result.get(1).getName());

		verify(cityRepository, times(1)).findByStatusOrNull(status);
	}

	@Test
	void testGetCityByStatus_NoResults() throws Exception {
		// Arrange
		Integer status = 2;

		when(cityRepository.findByStatusOrNull(status)).thenReturn(Collections.emptyList());

		// Act
		List<CityDTO> result = cityService.getCityByStatus(status);

		// Assert
		assertNotNull(result);
		assertTrue(result.isEmpty());

		verify(cityRepository, times(1)).findByStatusOrNull(status);
	}

	@Test
	void testGetCityByStatus_NullStatus() throws Exception {
		// Arrange
		Integer status = null;

		when(cityRepository.findByStatusOrNull(status)).thenReturn(Arrays.asList(city));

		// Act
		List<CityDTO> result = cityService.getCityByStatus(status);

		// Assert
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals("Yangon", result.get(0).getName());

		verify(cityRepository, times(1)).findByStatusOrNull(status);
	}

	@Test
	void testDeleteCity_Success() throws Exception {
		// Arrange
		Long cityId = 1L;

		when(cityRepository.findById(cityId)).thenReturn(Optional.of(city));

		// Act
		cityService.deleteCity(cityId);

		// Assert
		verify(cityRepository, times(1)).findById(cityId);
		verify(cityRepository, times(1)).delete(city);
	}

	@Test
	void testDeleteCity_NotFound() {
		// Arrange
		Long cityId = 999L;

		when(cityRepository.findById(cityId)).thenReturn(Optional.empty());

		// Act & Assert
		Exception exception = assertThrows(Exception.class, () -> {
			cityService.deleteCity(cityId);
		});

		assertEquals("City not found with id: " + cityId, exception.getMessage());

		verify(cityRepository, times(1)).findById(cityId);
		verify(cityRepository, never()).delete(any(City.class));
	}

	@Test
	void testMapToDTO_WithState() throws Exception {
		// Arrange
		City cityWithState = new City();
		cityWithState.setId(1L);
		cityWithState.setName("Yangon");
		cityWithState.setNameMm("ရန်ကုန်");
		cityWithState.setCode("YGN01");
		cityWithState.setStatus(1);
		cityWithState.setState(state);

		when(cityRepository.findById(1L)).thenReturn(Optional.of(cityWithState));
		CityDTO result = cityService.getCityById(1L);

		// Assert
		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Yangon", result.getName());
		assertEquals("ရန်ကုန်", result.getNameMm());
		assertEquals("YGN01", result.getCode());
		assertEquals(1, result.getStatus());
		assertNotNull(result.getState());
		assertEquals(1L, result.getState().getId());
		assertEquals("Yangon", result.getState().getName());
	}

	@Test
	void testMapToDTO_WithoutState() throws Exception {
		// Arrange
		City cityWithoutState = new City();
		cityWithoutState.setId(1L);
		cityWithoutState.setName("Yangon");
		cityWithoutState.setNameMm("ရန်ကုန်");
		cityWithoutState.setCode("YGN01");
		cityWithoutState.setStatus(1);
		cityWithoutState.setState(null);

		when(cityRepository.findById(1L)).thenReturn(Optional.of(cityWithoutState));

		// Act
		CityDTO result = cityService.getCityById(1L);

		// Assert
		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Yangon", result.getName());
		assertEquals("ရန်ကုန်", result.getNameMm());
		assertEquals("YGN01", result.getCode());
		assertEquals(1, result.getStatus());
		assertNull(result.getState());
	}
}