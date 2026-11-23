const form = document.querySelector("#copilot-form");
const input = document.querySelector("#copilot-input");

if (form && input) {
    form.addEventListener("submit", (event) => {
        event.preventDefault();
        const question = input.value.trim();
        if (!question) return;
        const message = document.createElement("div");
        message.className = "chat-message user";
        message.innerHTML = `<div><b>You</b><p></p></div>`;
        message.querySelector("p").textContent = question;
        form.before(message);
        input.value = "";
    });
}
