function initializeModals() {
	// Initialize Bootstrap modals
	console.log('Initializing modals...');
	const categoryModalElement = document.getElementById('categoryModal');
	const deleteModalElement = document.getElementById('deleteModal');
	console.log('Category modal element:', categoryModalElement);
	if (categoryModalElement) {
		categoryModal = new bootstrap.Modal(categoryModalElement, {
			backdrop: true,
			keyboard: true,
			focus: true
		});
		console.log(categoryModal)
	}

	if (deleteModalElement) {
		deleteModal = new bootstrap.Modal(deleteModalElement, {
			backdrop: true,
			keyboard: true,
			focus: true
		});
	}
}

function setupEventListeners() {
	// Form submission
	$('#categoryForm').on('submit', handleFormSubmit);

	$('#isPopularCheckbox').on('change', function() {
		$('#popularStatus').val(this.checked ? 1 : 0);
	});

	// Image preview
	$('#iconImageFile').on('change', function(e) {
		const file = e.target.files[0];
		if (file) {
			const reader = new FileReader();
			reader.onload = function(e) {
				$('#previewImage').attr('src', e.target.result);
				$('#imagePreview').show();
			};
			reader.readAsDataURL(file);
		}
	});

	$('#categoryModal').on('hidden.bs.modal', function() {
		resetModal();
	});
}

function loadCategories() {
	$('#loadingState').show();
	$('#categoriesTree').hide();
	$('#emptyState').hide();

	$.ajax({
		url: CONTEXT_PATH + 'api/categories/tree',
		type: 'GET',
		success: function(data) {
			categories = data;
			renderCategoriesTree(data);
			$('#loadingState').hide();

			if (data.length === 0) {
				$('#emptyState').show();
				$('#quickActions').hide();
			} else {
				$('#categoriesTree').show();
				$('#quickActions').show();
			}
		},
		error: function(xhr) {
			$('#loadingState').hide();
			showAlert('Error loading categories: ' + (xhr.responseText || 'Unknown error'), 'error');
		}
	});
}

function renderCategoriesTree(categories, parentElement = $('#categoriesTree'), level = 0) {
	if (!parentElement || parentElement.length === 0) {
		console.error('Parent element not found for rendering categories');
		return;
	}

	parentElement.empty();

	if (!categories || categories.length === 0) {
		parentElement.html('<div class="empty-state"><p>No categories found</p></div>');
		return;
	}

	categories.forEach(category => {
		const hasChildren = category.subCategories && category.subCategories.length > 0;
		const levelClass = `level-${Math.min(level, 5)}`; // Cap at level 5 for colors

		// Escape category name for HTML
		const escapedName = $('<div>').text(category.name).html();
		const escapedDescription = $('<div>').text(category.description || 'No description').html();

		const categoryElement = $(`
                    <div class="category-node card mb-3 ${levelClass}" data-category-id="${category.id}" data-level="${level}">
                        <div class="card-body py-3">
                            <div class="d-flex align-items-center">
                                <div class="drag-handle me-3" title="Drag to reorder">
                                    <i class="fas fa-grip-vertical text-muted"></i>
                                </div>
                                
                                ${hasChildren ?
				`<button class="btn btn-sm btn-outline-primary me-3 toggle-children" 
                                            data-bs-toggle="collapse" 
                                            data-bs-target="#children-${category.id}">
                                        <i class="fas fa-chevron-down"></i>
                                    </button>` :
				'<span class="me-3" style="width: 40px;"></span>'
			}
                                
                                <div class="category-icon me-3">
                                    ${category.iconImage ?
				`<img src="${category.iconImage}" alt="${escapedName}" class="rounded" style="width: 40px; height: 40px; object-fit: cover;">` :
				`<div class="bg-white rounded d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                                            <i class="fas fa-folder text-primary"></i>
                                        </div>`
			}
                                </div>
                                
                                <div class="flex-grow-1 me-3">
                                    <div class="d-flex align-items-center mb-1">
                                        <h6 class="mb-0 me-3">${escapedName}</h6>
                                        <span class="badge ${category.status === 1 ? 'bg-success' : 'bg-secondary'}">
                                            ${category.status === 1 ? 'Active' : 'Inactive'}
                                        </span>
                                    </div>
                                    <p class="small text-muted mb-1">${escapedDescription}</p>
                                    <div class="small">
                                        <span class="text-muted me-3">
                                            <i class="fas fa-sort-numeric-down me-1"></i>Order: ${category.sequence}
                                        </span>
                                        <span class="text-muted">
                                            <i class="fas fa-layer-group me-1"></i>Level: ${level + 1}
                                        </span>
                                    </div>
                                </div>
                                
                                <div class="btn-group">
                                    <button class="btn btn-sm btn-success" onclick="openAddSubModal(${category.id})" title="Add Sub-category">
                                        <i class="fas fa-plus"></i>
                                    </button>
                                    <button class="btn btn-sm btn-primary" onclick="openEditModal(${category.id})" title="Edit">
                                        <i class="fas fa-edit"></i>
                                    </button>
                                    <button class="btn btn-sm btn-danger" onclick="openDeleteModal(${category.id}, '${escapedName}', ${hasChildren})" title="Delete">
                                        <i class="fas fa-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                        ${hasChildren ?
				`<div class="collapse show" id="children-${category.id}">
                                <div class="children-container" data-parent-id="${category.id}"></div>
                            </div>` : ''
			}
                    </div>
                `);

		parentElement.append(categoryElement);

		// Render children recursively
		if (hasChildren) {
			const childrenContainer = $(`#children-${category.id} .children-container`);
			if (childrenContainer.length > 0) {
				// Add a subtle connector line for visual hierarchy
				if (level === 0) {
					childrenContainer.css('border-left', '2px dashed #dee2e6');
					childrenContainer.css('margin-left', '35px');
				} else {
					childrenContainer.css('border-left', '2px dashed #adb5bd');
					childrenContainer.css('margin-left', '30px');
				}
				childrenContainer.css('padding-left', '15px');
				childrenContainer.css('border-radius', '0');

				renderCategoriesTree(category.subCategories, childrenContainer, level + 1);
			}
		}
	});

	// Setup toggle handlers with better visual feedback
	$('.toggle-children').off('click').on('click', function() {
		const icon = $(this).find('i');
		const isExpanding = icon.hasClass('fa-chevron-down');

		icon.toggleClass('fa-chevron-down fa-chevron-up');

		// Add visual feedback
		if (isExpanding) {
			$(this).removeClass('btn-outline-primary').addClass('btn-primary');
		} else {
			$(this).removeClass('btn-primary').addClass('btn-outline-primary');
		}
	});

	// Add hover effects for better interactivity
	$('.category-node').hover(
		function() {
			/* $(this).css('transform', 'translateY(-2px)'); */
			$(this).css('box-shadow', '0 4px 8px rgba(0,0,0,0.15)');
		},
		function() {
			/*  $(this).css('transform', 'translateY(0)'); */
			$(this).css('box-shadow', '0 1px 3px rgba(0,0,0,0.1)');
		}
	);
}

function openAddModal() {
	$('#modalTitle').text('Add Root Category');
	$('#modalSubmitBtn').html('<span class="spinner-border spinner-border-sm me-2" role="status" style="display: none;"></span>Create Category');
	$('#parentId').val('');
	resetModal();

	if (categoryModal) {
		categoryModal.show();
	}
}

function openAddSubModal(parentId) {
	$('#modalTitle').text('Add Sub-category');
	$('#modalSubmitBtn').html('<span class="spinner-border spinner-border-sm me-2" role="status" style="display: none;"></span>Create Sub-category');
	$('#parentId').val(parentId);
	resetModal();

	if (categoryModal) {
		categoryModal.show();
	}
}

function openEditModal(categoryId) {
	const category = findCategoryById(categoryId);
	if (!category) {
		showToast('Category not found!', 'danger');
		return;
	}

	const isPopular = category.isPopular === true || category.popularStatus === 1;
	$('#isPopularCheckbox').prop('checked', isPopular);
	$('#popularStatus').val(isPopular ? 1 : 0);

	$('#modalTitle').text('Edit Category');
	$('#modalSubmitBtn').html('<span class="spinner-border spinner-border-sm me-2" role="status" style="display: none;"></span>Update Category');
	$('#categoryId').val(category.id);
	$('#name').val(category.name);
	$("#nameMm").val(category.nameMm);
	$('#description').val(category.description || '');
	$('#sequence').val(category.sequence);
	$('#status').val(category.status);
	$('#parentId').val(category.parentId || '');
	
	if (category.sizeTemplateId) {
		$('#sizeTemplateId').val(category.sizeTemplateId);
	} else {
		$('#sizeTemplateId').val(-1);
	}


	if (category.iconImage) {
		$('#previewImage').attr('src', category.iconImage);
		$('#imagePreview').show();
	}

	currentEditingId = categoryId;

	if (categoryModal) {
		categoryModal.show();
	}
}

function openDeleteModal(categoryId, categoryName, hasChildren) {
	$('#deleteCategoryName').text(categoryName);
	if (hasChildren) {
		$('#deleteWarning').show();
	} else {
		$('#deleteWarning').hide();
	}

	$('#confirmDeleteBtn').off('click').on('click', function() {
		deleteCategory(categoryId);
	});

	if (deleteModal) {
		deleteModal.show();
	}
}

function handleFormSubmit(e) {
	e.preventDefault();

	const nameInput = $('#name');
	if (!nameInput.val().trim()) {
		nameInput.addClass('is-invalid');
		return;
	}

	const formData = new FormData(this);
	const submitBtn = $('#modalSubmitBtn');
	const spinner = submitBtn.find('.spinner-border');

	submitBtn.prop('disabled', true);
	spinner.show();

	$.ajax({
		url: CONTEXT_PATH + 'api/categories',
		type: 'POST',
		data: formData,
		processData: false,
		contentType: false,
		success: function(response) {
			if (categoryModal) {
				categoryModal.hide();
			}
			showToast('Category saved successfully!', 'success');
			loadCategories();
		},
		error: function(xhr) {
			showToast('Error saving category: ' + (xhr.responseText || 'Unknown error'), 'danger');
		},
		complete: function() {
			submitBtn.prop('disabled', false);
			spinner.hide();
		}
	});
}

function deleteCategory(categoryId) {
	$.ajax({
		url: CONTEXT_PATH + 'api/categories/' + categoryId,
		type: 'DELETE',
		success: function(response) {
			if (deleteModal) {
				deleteModal.hide();
			}
			showToast('Category deleted successfully!', 'success');
			loadCategories();
		},
		error: function(xhr) {
			showToast('Error deleting category: ' + (xhr.responseText || 'Unknown error'), 'danger');
		}
	});
}

function resetModal() {
	const form = document.getElementById('categoryForm');
	if (form) {
		form.reset();
	}
	$('#categoryId').val('');
	$('#imagePreview').hide();
	$('.is-invalid').removeClass('is-invalid');
	currentEditingId = null;
	$('#isPopularCheckbox').prop('checked', false);
	$('#popularStatus').val(0);
}

function findCategoryById(id, categoryList = categories) {
	if (!categoryList || !Array.isArray(categoryList)) return null;

	for (const category of categoryList) {
		if (category.id === id) return category;
		if (category.subCategories && category.subCategories.length > 0) {
			const found = findCategoryById(id, category.subCategories);
			if (found) return found;
		}
	}
	return null;
}

/*function showAlert(message, type) {
	const alert = $(`
				<div class="alert alert-${type} alert-dismissible fade show" role="alert">
					<i class="fas ${type === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2"></i>
					${message}
					<button type="button" class="btn-close" data-bs-dismiss="alert"></button>
				</div>
			`);
	$('#ajaxAlerts').html(alert);

	setTimeout(() => {
		alert.alert('close');
	}, 5000);
}*/

function toggleAllCategories() {
	const isExpanded = $('#expandAllToggle').is(':checked');
	const action = isExpanded ? 'show' : 'hide';
	$('.manage-product-category-page .collapse').collapse(action);
}