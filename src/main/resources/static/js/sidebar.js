document.addEventListener("DOMContentLoaded", function () {
  const menuButton = document.getElementById("mobileMenuButton");
  const sidebarContainer = document.getElementById("sidebarContainer");
  const overlay = document.getElementById("sidebarOverlay");

  if (!menuButton || !sidebarContainer || !overlay) {
    return;
  }

  function openSidebar() {
    sidebarContainer.classList.remove("hidden");
    overlay.classList.remove("hidden");

    menuButton.setAttribute("aria-expanded", "true");
    menuButton.setAttribute("aria-label", "Close navigation menu");

    document.body.classList.add("overflow-hidden");
  }

  function closeSidebar() {
    sidebarContainer.classList.add("hidden");
    overlay.classList.add("hidden");

    menuButton.setAttribute("aria-expanded", "false");
    menuButton.setAttribute("aria-label", "Open navigation menu");

    document.body.classList.remove("overflow-hidden");
  }

  menuButton.addEventListener("click", function () {
    const isOpen = menuButton.getAttribute("aria-expanded") === "true";

    if (isOpen) {
      closeSidebar();
    } else {
      openSidebar();
    }
  });

  overlay.addEventListener("click", closeSidebar);

  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") {
      closeSidebar();
    }
  });

  window.addEventListener("resize", function () {
    if (window.innerWidth >= 768) {
      closeSidebar();
    }
  });
});
