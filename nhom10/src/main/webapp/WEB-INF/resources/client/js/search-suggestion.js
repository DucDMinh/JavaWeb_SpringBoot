// Search Suggestion System
let searchTimeout = null;
let currentSuggestions = [];
let selectedSuggestionIndex = -1;
let originalSearchValue = '';

document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.getElementById('searchInput');
    const suggestionDropdown = document.getElementById('suggestionDropdown');
    
    if (!searchInput || !suggestionDropdown) {
        return;
    }
    
    // Show default suggestions on focus (top 10 best-selling products)
    searchInput.addEventListener('focus', function() {
        originalSearchValue = this.value;
        if (this.value.trim() === '') {
            fetchSuggestions('');
        } else {
            showSuggestions();
        }
    });
    
    // Fetch suggestions as user types
    searchInput.addEventListener('input', function() {
        const query = this.value;
        originalSearchValue = query;
        
        // Clear previous timeout
        if (searchTimeout) {
            clearTimeout(searchTimeout);
        }
        
        // Debounce: wait 300ms after user stops typing
        searchTimeout = setTimeout(() => {
            fetchSuggestions(query);
        }, 300);
    });
    
    // Handle keyboard navigation
    searchInput.addEventListener('keydown', function(e) {
        const suggestions = suggestionDropdown.querySelectorAll('.suggestion-item');
        
        if (e.key === 'ArrowDown') {
            e.preventDefault();
            selectedSuggestionIndex = Math.min(selectedSuggestionIndex + 1, suggestions.length - 1);
            updateSelectedSuggestion(suggestions);
        } else if (e.key === 'ArrowUp') {
            e.preventDefault();
            selectedSuggestionIndex = Math.max(selectedSuggestionIndex - 1, -1);
            updateSelectedSuggestion(suggestions);
        } else if (e.key === 'Enter') {
            if (selectedSuggestionIndex >= 0 && suggestions[selectedSuggestionIndex]) {
                e.preventDefault();
                suggestions[selectedSuggestionIndex].click();
            }
        } else if (e.key === 'Escape') {
            hideSuggestions();
        }
    });
    
    // Hide suggestions when clicking outside
    document.addEventListener('click', function(e) {
        if (!searchInput.contains(e.target) && !suggestionDropdown.contains(e.target)) {
            hideSuggestions();
        }
    });
});

function fetchSuggestions(query) {
    const url = `/api/search/suggestions?query=${encodeURIComponent(query)}`;
    
    fetch(url)
        .then(response => response.json())
        .then(suggestions => {
            currentSuggestions = suggestions;
            displaySuggestions(suggestions, query);
        })
        .catch(error => {
            console.error('Error fetching suggestions:', error);
        });
}

function displaySuggestions(suggestions, query) {
    const dropdown = document.getElementById('suggestionDropdown');
    
    if (!suggestions || suggestions.length === 0) {
        hideSuggestions();
        return;
    }
    
    dropdown.innerHTML = '';
    selectedSuggestionIndex = -1;
    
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
            selectedSuggestionIndex = index;
            updateSelectedSuggestion(dropdown.querySelectorAll('.suggestion-item'));
        });
        
        item.addEventListener('mouseleave', function() {
            selectedSuggestionIndex = -1;
            restoreOriginalValue();
            updateSelectedSuggestion(dropdown.querySelectorAll('.suggestion-item'));
        });
        
        item.addEventListener('click', function() {
            originalSearchValue = suggestion;
            document.getElementById('searchInput').value = suggestion;
            hideSuggestions();
            filterProducts(0);
        });
        
        dropdown.appendChild(item);
    });
    
    showSuggestions();
}

function updateSelectedSuggestion(suggestions) {
    suggestions.forEach((item, index) => {
        if (index === selectedSuggestionIndex) {
            item.style.backgroundColor = '#f0f0f0';
            item.scrollIntoView({ block: 'nearest' });
            document.getElementById('searchInput').value = currentSuggestions[index];
        } else {
            item.style.backgroundColor = 'white';
        }
    });
}

function restoreOriginalValue() {
    document.getElementById('searchInput').value = originalSearchValue;
}

function showSuggestions() {
    const dropdown = document.getElementById('suggestionDropdown');
    dropdown.style.display = 'block';
}

function hideSuggestions() {
    const dropdown = document.getElementById('suggestionDropdown');
    dropdown.style.display = 'none';
    selectedSuggestionIndex = -1;
}
