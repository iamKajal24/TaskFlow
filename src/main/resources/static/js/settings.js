document.addEventListener("DOMContentLoaded", function () {
  const prioritySelect = document.getElementById("defaultPriority");
  const taskViewSelect = document.getElementById("defaultTaskView");
  const saveButton = document.getElementById("savePreferencesButton");
  const message = document.getElementById("settingsMessage");
  const themeOptions = document.querySelectorAll("[data-theme-option]");

  const SETTINGS_KEY = "taskflow-preferences";

  // Load saved task preferences
  function loadPreferences() {
    try {
      const saved = JSON.parse(localStorage.getItem(SETTINGS_KEY));

      if (!saved) return;

      if (saved.defaultPriority) {
        prioritySelect.value = saved.defaultPriority;
      }

      if (saved.defaultTaskView) {
        taskViewSelect.value = saved.defaultTaskView;
      }
    } catch (error) {
      console.error("Unable to load task preferences:", error);
    }
  }

  // Update selected theme preview
  function updateThemeSelection() {
    const currentTheme = localStorage.getItem("taskflow-theme") || "system";

    themeOptions.forEach(function (button) {
      const isSelected = button.dataset.themeOption === currentTheme;
      const check = button.querySelector(".theme-check");

      if (check) {
        check.classList.toggle("hidden", !isSelected);
      }
    });
  }

  // Save task preferences
  if (saveButton) {
    saveButton.addEventListener("click", function () {
      const preferences = {
        defaultPriority: prioritySelect.value,
        defaultTaskView: taskViewSelect.value,
      };

      try {
        localStorage.setItem(SETTINGS_KEY, JSON.stringify(preferences));

        message.textContent =
          "Your task preferences have been saved successfully.";
        message.classList.remove("text-slate-500", "dark:text-slate-400");
        message.classList.add("text-emerald-600", "dark:text-emerald-400");
      } catch (error) {
        message.textContent = "Unable to save preferences. Please try again.";
        console.error("Unable to save preferences:", error);
      }
    });
  }

  // Refresh theme selection when a theme is selected
  themeOptions.forEach(function (button) {
    button.addEventListener("click", updateThemeSelection);
  });

  loadPreferences();
  updateThemeSelection();
});
