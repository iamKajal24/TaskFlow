document.addEventListener("DOMContentLoaded", function () {
  const themeToggle = document.getElementById("themeToggle");
  const themeIcon = document.getElementById("themeIcon");
  const themeOptions = document.querySelectorAll("[data-theme-option]");

  const THEME_KEY = "taskflow-theme";
  const mediaQuery = window.matchMedia("(prefers-color-scheme: dark)");

  function getSavedTheme() {
    const savedTheme = localStorage.getItem(THEME_KEY);

    return ["light", "dark", "system"].includes(savedTheme)
      ? savedTheme
      : "system";
  }

  function applyTheme(theme) {
    const isDark =
      theme === "dark" || (theme === "system" && mediaQuery.matches);

    document.documentElement.classList.toggle("dark", isDark);
    localStorage.setItem(THEME_KEY, theme);

    // Update navbar icon
    if (themeIcon) {
      themeIcon.innerHTML = isDark
        ? '<path d="M20.5 15.5A8.5 8.5 0 0 1 8.5 3.5 8.5 8.5 0 1 0 20.5 15.5Z" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"></path>'
        : '<circle cx="12" cy="12" r="4" stroke-width="1.8"></circle><path d="M12 2v2m0 16v2M4.93 4.93l1.42 1.42m11.3 11.3 1.42 1.42M2 12h2m16 0h2M4.93 19.07l1.42-1.42m11.3-11.3 1.42-1.42" stroke-width="1.8" stroke-linecap="round"></path>';
    }

    if (themeToggle) {
      themeToggle.setAttribute(
        "aria-label",
        isDark ? "Switch to light mode" : "Switch to dark mode",
      );
    }

    // Update Settings selection
    themeOptions.forEach(function (button) {
      const isActive = button.dataset.themeOption === theme;

      button.setAttribute("aria-pressed", String(isActive));

      const check = button.querySelector(".theme-check");
      if (check) {
        check.classList.toggle("hidden", !isActive);
      }

      button.classList.toggle("border-indigo-600", isActive);
      button.classList.toggle("bg-indigo-50", isActive);
      button.classList.toggle("text-indigo-700", isActive);

      button.classList.toggle("dark:border-indigo-400", isActive);
      button.classList.toggle("dark:bg-indigo-500/15", isActive);
      button.classList.toggle("dark:text-indigo-300", isActive);

      button.classList.toggle("border-slate-200", !isActive);
      button.classList.toggle("dark:border-slate-700", !isActive);
    });
  }

  // Initial theme
  applyTheme(getSavedTheme());

  // Navbar toggle
  if (themeToggle) {
    themeToggle.addEventListener("click", function () {
      const currentTheme = getSavedTheme();

      const isCurrentlyDark =
        currentTheme === "dark" ||
        (currentTheme === "system" && mediaQuery.matches);

      applyTheme(isCurrentlyDark ? "light" : "dark");
    });
  }

  // Settings buttons
  themeOptions.forEach(function (button) {
    button.addEventListener("click", function () {
      applyTheme(button.dataset.themeOption);
    });
  });

  // Follow operating system changes in System mode
  mediaQuery.addEventListener("change", function () {
    if (getSavedTheme() === "system") {
      applyTheme("system");
    }
  });
});
