document.addEventListener("DOMContentLoaded", function () {
  const modal = document.getElementById("deleteTaskModal");
  const modalPanel = document.getElementById("deleteModalPanel");
  const taskName = document.getElementById("deleteTaskName");
  const cancelButton = document.getElementById("cancelDeleteButton");
  const confirmButton = document.getElementById("confirmDeleteButton");

  if (!modal || !modalPanel || !cancelButton || !confirmButton) {
    return;
  }

  let selectedForm = null;
  let previousFocus = null;

  function openModal(form) {
    selectedForm = form;
    previousFocus = document.activeElement;

    const title = form.dataset.taskTitle;

    if (title && taskName) {
      taskName.textContent = title;
      taskName.classList.remove("hidden");
    } else if (taskName) {
      taskName.classList.add("hidden");
    }

    modal.classList.remove("hidden");
    modal.classList.add("flex");
    document.body.classList.add("overflow-hidden");

    requestAnimationFrame(function () {
      modalPanel.classList.remove("scale-95", "opacity-0");
      modalPanel.classList.add("scale-100", "opacity-100");
      cancelButton.focus();
    });
  }

  function closeModal() {
    modalPanel.classList.add("scale-95", "opacity-0");
    modalPanel.classList.remove("scale-100", "opacity-100");

    modal.classList.add("hidden");
    modal.classList.remove("flex");
    document.body.classList.remove("overflow-hidden");

    selectedForm = null;

    if (previousFocus) {
      previousFocus.focus();
    }
  }

  document.querySelectorAll(".delete-task-form").forEach(function (form) {
    form.addEventListener("submit", function (event) {
      event.preventDefault();
      openModal(form);
    });
  });

  cancelButton.addEventListener("click", closeModal);

  modal.addEventListener("click", function (event) {
    if (event.target === modal) {
      closeModal();
    }
  });

  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape" && !modal.classList.contains("hidden")) {
      closeModal();
    }
  });

  confirmButton.addEventListener("click", function () {
    if (selectedForm) {
      HTMLFormElement.prototype.submit.call(selectedForm);
    }
  });
});
