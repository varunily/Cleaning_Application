document.querySelectorAll('input[type="file"]').forEach((input) => {
    input.addEventListener("change", () => {
        const label = input.closest("label");
        const selected = input.files.length ? input.files[0].name : "Upload photo proof";
        label.querySelector("span").textContent = selected;
    });
});
