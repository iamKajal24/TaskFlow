document.addEventListener("DOMContentLoaded", function () {
  // FRONTEND: Get the mobile search button, panel, and input.
  const searchButton = document.getElementById("mobileSearchButton");
  const searchPanel = document.getElementById("mobileSearchPanel");
  const searchInput = document.getElementById("mobileGlobalSearch");

  // FRONTEND: Stop safely if the required HTML elements are missing.
  if (!searchButton || !searchPanel || !searchInput) {
    return;
  }

  // FRONTEND: Open the mobile search panel and focus its input.
  function openSearch() {
    searchPanel.classList.remove("hidden");
    searchButton.setAttribute("aria-expanded", "true");
    searchButton.setAttribute("aria-label", "Close search");

    searchInput.focus();
  }

  // FRONTEND: Close the panel and restore the button's accessibility state.
  function closeSearch() {
    searchPanel.classList.add("hidden");
    searchButton.setAttribute("aria-expanded", "false");
    searchButton.setAttribute("aria-label", "Search workspace");
  }

  // FRONTEND: Toggle the search panel when the mobile search icon is clicked.
  searchButton.addEventListener("click", function () {
    const isOpen = !searchPanel.classList.contains("hidden");

    if (isOpen) {
      closeSearch();
    } else {
      openSearch();
    }
  });

  // FRONTEND: Close the search panel when Escape is pressed.
  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") {
      closeSearch();
    }
  });

  // FRONTEND: Close the mobile panel when switching to tablet or desktop width.
  window.addEventListener("resize", function () {
    if (window.innerWidth >= 768) {
      closeSearch();
    }
  });
});
