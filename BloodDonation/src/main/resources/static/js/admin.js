// Ask before deleting a donor
document.querySelectorAll("form[data-confirm]").forEach(form => {
    form.addEventListener("submit", event => {
        if (!confirm(form.dataset.confirm)) event.preventDefault();
    });
});
