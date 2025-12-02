// Navbar Search Suggestion System
let navbarSearchTimeout = null;
let navbarCurrentSuggestions = [];
let navbarSelectedSuggestionIndex = -1;
let navbarOriginalSearchValue = '';

document.addEventListener('DOMContentLoaded', function() {
    const navbarSearchInput = document.getElementById('navbarSearchInput');
    const navbarSuggestionDropdown = document.getElementById('navbarSuggestionDropdown');
    
    if (!navbarSearchInput || !navbarSuggestionDropdown) {
        return;
    }
    
    // Populate search input from URL parameter if exists
    const urlParams = new URLSearchParams(window.location.search);
    const searchParam = urlParams.get('search');
    if (searchParam) {
        navbarSearchInput.value = searchParam;
        navbarOriginalSearchValue = searchParam;
    }
    
    // Show default suggestions on focus (top 10 best-selling products)
    navbarSearchInput.addEventListener('focus', function() {
        navbarOriginalSearchValue = this.value;
        if (this.value.trim() === '') {
            fetchNavbarSuggestions('');
        } else {
            showNavbarSuggestions();
        }
    });
    
    // Fetch suggestions as user types
    navbarSearchInput.addEventListener('input', function() {
        const query = this.value;
        navbarOriginalSearchValue = query;
        
        // Clear previous timeout
        if (navbarSearchTimeout) {
            clearTimeout(navbarSearchTimeout);
        }
        
        // Debounce: wait 300ms after user stops typing
        navbarSearchTimeout = setTimeout(() => {
            fetchNavbarSuggestions(query);
        }, 300);
    });
    
    // Handle keyboard navigation
    navbarSearchInput.addEventListener('keydown', function(e) {
        const suggestions = navbarSuggestionDropdown.querySelectorAll('.suggestion-item');
        
        if (e.key === 'ArrowDown') {
            e.preventDefault();
            navbarSelectedSuggestionIndex = Math.min(navbarSelectedSuggestionIndex + 1, suggestions.length - 1);
            updateNavbarSelectedSuggestion(suggestions);
        } else if (e.key === 'ArrowUp') {
            e.preventDefault();
            navbarSelectedSuggestionIndex = Math.max(navbarSelectedSuggestionIndex - 1, -1);
            updateNavbarSelectedSuggestion(suggestions);
        } else if (e.key === 'Enter') {
            if (navbarSelectedSuggestionIndex >= 0 && suggestions[navbarSelectedSuggestionIndex]) {
                e.preventDefault();
                suggestions[navbarSelectedSuggestionIndex].click();
            }
        } else if (e.key === 'Escape') {
            hideNavbarSuggestions();
        }
    });
    
    // Hide suggestions when clicking outside
    document.addEventListener('click', function(e) {
        if (!navbarSearchInput.contains(e.target) && !navbarSuggestionDropdown.contains(e.target)) {
            hideNavbarSuggestions();
        }
    });
});

function fetchNavbarSuggestions(query) {
    const url = `/api/search/suggestions?query=${encodeURIComponent(query)}`;
    
    fetch(url)
        .then(response => response.json())
        .then(suggestions => {
            navbarCurrentSuggestions = suggestions;
            displayNavbarSuggestions(suggestions, query);
        })
        .catch(error => {
            console.error('Error fetching suggestions:', error);
        });
}

function displayNavbarSuggestions(suggestions, query) {
    const dropdown = document.getElementById('navbarSuggestionDropdown');
    
    if (!suggestions || suggestions.length === 0) {
        hideNavbarSuggestions();
        return;
    }
    
    dropdown.innerHTML = '';
    navbarSelectedSuggestionIndex = -1;
    
    suggestions.forEach((suggestion, index) => {
        const item = document.createElement('div');
        item.className = 'suggestion-item p-2 cursor-pointer';
        item.style.cursor = 'pointer';
        
        // Highlight matching part
        const lowerSuggestion = suggestion.toLowerCase();
        const lowerQuery = query.toLowerCase();
        
        if (lowerQuery && lowerSuggestion.includes(lowerQuery)) {
            const startIndex = lowerSuggestion.indexOf(lowerQuery);
            const endIndex = startIndex + lowerQuery.length;
            
            const before = suggestion.substring(0, startIndex);
            const match = suggestion.substring(startIndex, endIndex);
            const after = suggestion.substring(endIndex);
            
            item.innerHTML = `
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="me-2" viewBox="0 0 16 16">
                    <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001c.03.04.062.078.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1.007 1.007 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0z"/>
                </svg>
                ${before}<strong>${match}</strong>${after}
            `;
        } else {
            item.innerHTML = `
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="me-2" viewBox="0 0 16 16">
                    <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001c.03.04.062.078.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1.007 1.007 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0z"/>
                </svg>
                ${suggestion}
            `;
        }
        
        item.addEventListener('mouseenter', function() {
            navbarSelectedSuggestionIndex = index;
            updateNavbarSelectedSuggestion(dropdown.querySelectorAll('.suggestion-item'));
        });
        
        item.addEventListener('mouseleave', function() {
            navbarSelectedSuggestionIndex = -1;
            restoreNavbarOriginalValue();
            updateNavbarSelectedSuggestion(dropdown.querySelectorAll('.suggestion-item'));
        });
        
        item.addEventListener('click', function() {
            navbarOriginalSearchValue = suggestion;
            document.getElementById('navbarSearchInput').value = suggestion;
            hideNavbarSuggestions();
            // Submit the form to redirect to products page
            document.getElementById('navbarSearchForm').submit();
        });
        
        dropdown.appendChild(item);
    });
    
    showNavbarSuggestions();
}

function updateNavbarSelectedSuggestion(suggestions) {
    suggestions.forEach((item, index) => {
        if (index === navbarSelectedSuggestionIndex) {
            item.style.backgroundColor = '#f0f0f0';
            item.scrollIntoView({ block: 'nearest' });
            document.getElementById('navbarSearchInput').value = navbarCurrentSuggestions[index];
        } else {
            item.style.backgroundColor = 'white';
        }
    });
}

function restoreNavbarOriginalValue() {
    document.getElementById('navbarSearchInput').value = navbarOriginalSearchValue;
}

function showNavbarSuggestions() {
    const dropdown = document.getElementById('navbarSuggestionDropdown');
    dropdown.style.display = 'block';
}

function hideNavbarSuggestions() {
    const dropdown = document.getElementById('navbarSuggestionDropdown');
    dropdown.style.display = 'none';
    navbarSelectedSuggestionIndex = -1;
}
