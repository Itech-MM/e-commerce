package org.flexitech.projects.ecommerce.services.zone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.entities.zone.Zone;
import org.flexitech.projects.ecommerce.persistence.repositories.city.CityRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.zone.ZoneRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.zone.ZoneSpecification;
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
public class ZoneServiceImplTest {

	@Mock
	private ZoneRepository zoneRepository;

	@Mock
	private StateRepository stateRepository;

	@Mock
	private CityRepository cityRepository;

	@Mock
	private AuthenticationService authenticationService;

	@InjectMocks
	private ZoneServiceImpl zoneService;

	private User user;
	private State state;
	private City city;
	private StateDTO stateDTO;
	private CityDTO cityDTO;
	private Zone zone;
	private ZoneDTO zoneDTO;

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

		city = new City();
		city.setId(1L);
		city.setName("Yangon");
		city.setNameMm("ရန်ကုန်");
		city.setCode("YGN01");
		city.setStatus(1);
		city.setState(state);

		stateDTO = new StateDTO();
		stateDTO.setId(1L);
		stateDTO.setName("Yangon");
		stateDTO.setNameMM("ရန်ကုန်");
		stateDTO.setCode("YGN");
		stateDTO.setNrcCode("14");
		stateDTO.setStatus(1);

		cityDTO = new CityDTO();
		cityDTO.setId(1L);
		cityDTO.setName("Yangon");
		cityDTO.setNameMm("ရန်ကုန်");
		cityDTO.setCode("YGN01");
		cityDTO.setStatus(1);
		cityDTO.setState(stateDTO);

		zone = new Zone();
		zone.setId(1L);
		zone.setName("Downtown");
		zone.setCode("DT01");
		zone.setStatus(1);
		//zone.setState(state);
		//zone.setCity(city);
		zone.setCreatedBy(user);
		zone.setCreatedTime(new Date());

		zoneDTO = new ZoneDTO();
		zoneDTO.setId(1L);
		zoneDTO.setName("Downtown");
		zoneDTO.setCode("DT01");
		zoneDTO.setStatus(1);
		//zoneDTO.setState(stateDTO);
		//zoneDTO.setCity(cityDTO);
	}

	@Test
	void testManageZone_CreateNew() throws Exception {
		ZoneDTO inputDTO = new ZoneDTO();
		inputDTO.setName("Downtown");
		inputDTO.setCode("DT01");
		inputDTO.setStatus(1);
		//inputDTO.setState(stateDTO);
		//inputDTO.setCity(cityDTO);

		Zone savedZone = new Zone();
		savedZone.setId(2L);
		savedZone.setName("Downtown");
		savedZone.setCode("DT01");
		savedZone.setStatus(1);
		//savedZone.setState(state);
		//savedZone.setCity(city);
		savedZone.setCreatedBy(user);
		savedZone.setCreatedTime(new Date());

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(stateRepository.findById(1L)).thenReturn(Optional.of(state));
		when(cityRepository.findById(1L)).thenReturn(Optional.of(city));
		when(zoneRepository.save(any(Zone.class))).thenReturn(savedZone);

		ZoneDTO result = zoneService.manageZone(inputDTO);

		assertNotNull(result);
		assertEquals(2L, result.getId());
		assertEquals("Downtown", result.getName());
		assertEquals("DT01", result.getCode());
		assertEquals(1, result.getStatus());
		//assertNotNull(result.getState());
		//assertEquals(1L, result.getState().getId());
		//assertNotNull(result.getCity());
		//assertEquals(1L, result.getCity().getId());

		verify(authenticationService).getLoggedInUser();
		verify(stateRepository).findById(1L);
		verify(cityRepository).findById(1L);
		verify(zoneRepository).save(any(Zone.class));
		verify(zoneRepository, never()).findById(anyLong());
	}

	@Test
	void testManageZone_UpdateExisting() throws Exception {
		ZoneDTO inputDTO = new ZoneDTO();
		inputDTO.setId(1L);
		inputDTO.setName("Downtown Updated");
		inputDTO.setCode("DT01U");
		inputDTO.setStatus(2);
		//inputDTO.setState(stateDTO);
		//inputDTO.setCity(cityDTO);

		Zone existingZone = new Zone();
		existingZone.setId(1L);
		existingZone.setName("Downtown");
		existingZone.setCode("DT01");
		existingZone.setStatus(1);
		//existingZone.setState(state);
		//existingZone.setCity(city);
		existingZone.setCreatedBy(user);
		existingZone.setCreatedTime(new Date());

		Zone savedZone = new Zone();
		savedZone.setId(1L);
		savedZone.setName("Downtown Updated");
		savedZone.setCode("DT01U");
		savedZone.setStatus(2);
		//savedZone.setState(state);
		//savedZone.setCity(city);
		savedZone.setCreatedBy(user);
		savedZone.setCreatedTime(existingZone.getCreatedTime());
		savedZone.setUpdatedBy(user);
		savedZone.setUpdatedTime(new Date());

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(zoneRepository.findById(1L)).thenReturn(Optional.of(existingZone));
		when(stateRepository.findById(1L)).thenReturn(Optional.of(state));
		when(cityRepository.findById(1L)).thenReturn(Optional.of(city));
		when(zoneRepository.save(any(Zone.class))).thenReturn(savedZone);

		ZoneDTO result = zoneService.manageZone(inputDTO);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Downtown Updated", result.getName());
		assertEquals("DT01U", result.getCode());
		assertEquals(2, result.getStatus());

		verify(authenticationService).getLoggedInUser();
		verify(zoneRepository).findById(1L);
		verify(stateRepository).findById(1L);
		verify(cityRepository).findById(1L);
		verify(zoneRepository).save(any(Zone.class));
	}

	@Test
	void testManageZone_UpdateNonExistent() {
		ZoneDTO inputDTO = new ZoneDTO();
		inputDTO.setId(999L);
		inputDTO.setName("Non-existent");

		when(zoneRepository.findById(999L)).thenReturn(Optional.empty());

		Exception exception = assertThrows(Exception.class, () -> {
			zoneService.manageZone(inputDTO);
		});

		assertEquals("Zone doesn't exist with id: " + inputDTO.getId(), exception.getMessage());

		verify(zoneRepository).findById(999L);
		verify(zoneRepository, never()).save(any(Zone.class));
	}

	@Test
	void testManageZone_StateNotFound() {
		ZoneDTO inputDTO = new ZoneDTO();
		inputDTO.setName("Downtown");
		//inputDTO.setState(stateDTO);

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(stateRepository.findById(1L)).thenReturn(Optional.empty());

		Exception exception = assertThrows(Exception.class, () -> {
			zoneService.manageZone(inputDTO);
		});

		assertEquals("State not found with id: " + stateDTO.getId(), exception.getMessage());

		verify(authenticationService).getLoggedInUser();
		verify(stateRepository).findById(1L);
		verify(zoneRepository, never()).save(any(Zone.class));
	}

	@Test
	void testManageZone_CityNotFound() {
		ZoneDTO inputDTO = new ZoneDTO();
		inputDTO.setName("Downtown");
		//inputDTO.setCity(cityDTO);

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(cityRepository.findById(1L)).thenReturn(Optional.empty());

		Exception exception = assertThrows(Exception.class, () -> {
			zoneService.manageZone(inputDTO);
		});

		assertEquals("City not found with id: " + cityDTO.getId(), exception.getMessage());

		verify(authenticationService).getLoggedInUser();
		verify(cityRepository).findById(1L);
		verify(zoneRepository, never()).save(any(Zone.class));
	}

	@Test
	void testManageZone_NoStateAndCity() throws Exception {
		ZoneDTO inputDTO = new ZoneDTO();
		inputDTO.setName("Downtown");
		inputDTO.setCode("DT01");
		inputDTO.setStatus(1);

		Zone savedZone = new Zone();
		savedZone.setId(2L);
		savedZone.setName("Downtown");
		savedZone.setCode("DT01");
		savedZone.setStatus(1);
		//savedZone.setState(null);
		//savedZone.setCity(null);
		savedZone.setCreatedBy(user);
		savedZone.setCreatedTime(new Date());

		when(authenticationService.getLoggedInUser()).thenReturn(user);
		when(zoneRepository.save(any(Zone.class))).thenReturn(savedZone);

		ZoneDTO result = zoneService.manageZone(inputDTO);

		assertNotNull(result);
		assertEquals(2L, result.getId());
		assertEquals("Downtown", result.getName());
		//assertNull(result.getState());
		//assertNull(result.getCity());

		verify(authenticationService).getLoggedInUser();
		verify(stateRepository, never()).findById(anyLong());
		verify(cityRepository, never()).findById(anyLong());
		verify(zoneRepository).save(any(Zone.class));
	}

	@Test
	void testGetZoneById_Success() throws Exception {
		Long zoneId = 1L;
		when(zoneRepository.findById(zoneId)).thenReturn(Optional.of(zone));

		ZoneDTO result = zoneService.getZoneById(zoneId);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Downtown", result.getName());
		assertEquals("DT01", result.getCode());
		assertEquals(1, result.getStatus());
		//assertNotNull(result.getState());
		//assertEquals(1L, result.getState().getId());
		//assertNotNull(result.getCity());
		//assertEquals(1L, result.getCity().getId());

		verify(zoneRepository).findById(zoneId);
	}

	@Test
	void testGetZoneById_NotFound() {
		Long zoneId = 999L;
		when(zoneRepository.findById(zoneId)).thenReturn(Optional.empty());

		Exception exception = assertThrows(Exception.class, () -> {
			zoneService.getZoneById(zoneId);
		});

		assertEquals("City not found with id: " + zoneId, exception.getMessage());

		verify(zoneRepository).findById(zoneId);
	}

	@Test
	void testValidateZoneDTO_DuplicateName() {
		ZoneDTO dto = new ZoneDTO();
		dto.setId(null);
		dto.setName("Downtown");
		dto.setCode("DT01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "zoneDTO");

		when(zoneRepository.existsByNameIgnoringId("Downtown", null)).thenReturn(true);

		zoneService.validateZoneDTO(dto, bindingResult);

		assertTrue(bindingResult.hasErrors());
		assertTrue(bindingResult.hasFieldErrors("name"));
		assertEquals("Unique.zoneDTO.name", bindingResult.getFieldError("name").getCode());

		verify(zoneRepository).existsByNameIgnoringId("Downtown", null);
	}

	@Test
	void testValidateZoneDTO_DuplicateCode() {
		ZoneDTO dto = new ZoneDTO();
		dto.setId(1L);
		dto.setName("Downtown");
		dto.setCode("DT01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "zoneDTO");

		when(zoneRepository.existsByCodeIgnoringId("DT01", 1L)).thenReturn(true);

		zoneService.validateZoneDTO(dto, bindingResult);

		assertTrue(bindingResult.hasErrors());
		assertTrue(bindingResult.hasFieldErrors("code"));
		assertEquals("Unique.zoneDTO.code", bindingResult.getFieldError("code").getCode());

		verify(zoneRepository).existsByCodeIgnoringId("DT01", 1L);
	}

	@Test
	void testValidateZoneDTO_NoDuplicates() {
		ZoneDTO dto = new ZoneDTO();
		dto.setId(1L);
		dto.setName("Downtown");
		dto.setCode("DT01");

		BindingResult bindingResult = new BeanPropertyBindingResult(dto, "zoneDTO");

		when(zoneRepository.existsByNameIgnoringId("Downtown", 1L)).thenReturn(false);
		when(zoneRepository.existsByCodeIgnoringId("DT01", 1L)).thenReturn(false);

		zoneService.validateZoneDTO(dto, bindingResult);

		assertTrue(!bindingResult.hasErrors());

		verify(zoneRepository).existsByNameIgnoringId("Downtown", 1L);
		verify(zoneRepository).existsByCodeIgnoringId("DT01", 1L);
	}

	@Test
	void testSearchZone_Success() {
		ZoneSearchDTO searchDTO = new ZoneSearchDTO();
		searchDTO.setPageNo(1);
		searchDTO.setLimit(10);
		searchDTO.setName("Downtown");
		searchDTO.setStatus(1);

		Page<Zone> page = new PageImpl<>(Arrays.asList(zone));
		Pageable pageable = PageRequest.of(0, 10, Sort.by("createdTime").descending());

		when(zoneRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

		SearchResultDTO<ZoneDTO> result = zoneService.searchZone(searchDTO);

		assertNotNull(result);
		assertEquals(1, result.getPageNo());
		assertEquals(10, result.getLimit());
		assertEquals(1, result.getTotalRecords());
		assertEquals(1, result.getTotalPage());
		assertEquals(1, result.getPageCount());
		assertTrue(result.getResults().size() > 0);
		assertEquals("Downtown", result.getResults().get(0).getName());

		verify(zoneRepository).findAll(any(Specification.class), any(Pageable.class));
	}

	@Test
	void testSearchZone_DefaultPagination() {
		ZoneSearchDTO searchDTO = new ZoneSearchDTO();

		Page<Zone> page = new PageImpl<>(Collections.emptyList());

		when(zoneRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

		SearchResultDTO<ZoneDTO> result = zoneService.searchZone(searchDTO);

		assertNotNull(result);
		assertEquals(1, result.getPageNo());

		verify(zoneRepository).findAll(any(Specification.class), any(Pageable.class));
	}

	@Test
	void testDeleteZone_Success() throws Exception {
		Long zoneId = 1L;

		when(zoneRepository.findById(zoneId)).thenReturn(Optional.of(zone));

		zoneService.deleteZone(zoneId);

		verify(zoneRepository).findById(zoneId);
		verify(zoneRepository).delete(zone);
	}

	@Test
	void testDeleteZone_NotFound() {
		Long zoneId = 999L;

		when(zoneRepository.findById(zoneId)).thenReturn(Optional.empty());

		Exception exception = assertThrows(Exception.class, () -> {
			zoneService.deleteZone(zoneId);
		});

		assertEquals("Zone not found with id: " + zoneId, exception.getMessage());

		verify(zoneRepository).findById(zoneId);
		verify(zoneRepository, never()).delete(any(Zone.class));
	}

	@Test
	void testMapToDTO_WithStateAndCity() throws Exception {
		when(zoneRepository.findById(1L)).thenReturn(Optional.of(zone));

		ZoneDTO result = zoneService.getZoneById(1L);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Downtown", result.getName());
		assertEquals("DT01", result.getCode());
		assertEquals(1, result.getStatus());
	/*	assertNotNull(result.getState());
		assertEquals(1L, result.getState().getId());
		assertEquals("Yangon", result.getState().getName());
		assertNotNull(result.getCity());
		assertEquals(1L, result.getCity().getId());
		assertEquals("Yangon", result.getCity().getName());
		assertNotNull(result.getCity().getState());
		assertEquals(1L, result.getCity().getState().getId());*/
	}

	@Test
	void testMapToDTO_WithoutStateAndCity() throws Exception {
		Zone zoneWithoutRelations = new Zone();
		zoneWithoutRelations.setId(2L);
		zoneWithoutRelations.setName("Downtown");
		zoneWithoutRelations.setCode("DT01");
		zoneWithoutRelations.setStatus(1);
		//zoneWithoutRelations.setState(null);
		//zoneWithoutRelations.setCity(null);

		when(zoneRepository.findById(2L)).thenReturn(Optional.of(zoneWithoutRelations));

		ZoneDTO result = zoneService.getZoneById(2L);

		assertNotNull(result);
		assertEquals(2L, result.getId());
		assertEquals("Downtown", result.getName());
		assertEquals("DT01", result.getCode());
		assertEquals(1, result.getStatus());
		/*assertNull(result.getState());
		assertNull(result.getCity());*/
	}
	
	// to ask
		public SearchResultDTO<ZoneDTO> searchZone(ZoneSearchDTO searchDTO) {

			/*Specification<Zone> specification = ZoneSpecification.searchZone(searchDTO);

			int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;

			int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
					: CommonConstants.ROW_PER_PAGE;

			Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("createdTime").descending());

			Page<Zone> pageResult = zoneRepository.findAll(specification, pageable);

			List<ZoneDTO> dtoList = pageResult.getContent().stream().map(this::mapToDTO).collect(Collectors.toList());

			SearchResultDTO<ZoneDTO> result = new SearchResultDTO<>();
			result.setPageNo(pageNo + 1);
			result.setLimit(limit);
			result.setTotalRecords((int) pageResult.getTotalElements());
			result.setTotalPage(pageResult.getTotalPages());
			result.setResults(dtoList);
			result.setPageCount(dtoList.size());
			result.setHasNextPage(pageResult.hasNext());*/

			return null;
		}

}