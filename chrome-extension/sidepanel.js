const inputText = document.getElementById("inputText");
const translateBtn = document.getElementById("translateBtn");
const speakBtn = document.getElementById("speakBtn");
const resultBox = document.getElementById("resultBox");
const resultText = document.getElementById("resultText");
const errorText = document.getElementById("errorText");
const apiUrl = document.getElementById("apiUrl");
const username = document.getElementById("username");
const password = document.getElementById("password");
const saveSettings = document.getElementById("saveSettings");

const DEFAULTS = {
    apiUrl: "http://localhost:8080/darija-translator/api/translator",
    username: "admin",
    password: "admin123"
};

function setError(message) {
    errorText.hidden = !message;
    errorText.textContent = message || "";
}

function applySelection(text) {
    if (typeof text === "string" && text.trim()) {
        inputText.value = text.trim();
    }
}

async function loadSettings() {
    const stored = await chrome.storage.local.get(DEFAULTS);
    apiUrl.value = stored.apiUrl;
    username.value = stored.username;
    password.value = stored.password;
}

async function consumePendingText() {
    const { pendingText } = await chrome.storage.session.get("pendingText");
    applySelection(pendingText || "");
    await chrome.storage.session.remove("pendingText");
}

chrome.runtime.onMessage.addListener((message) => {
    if (message && message.type === "SELECTION") {
        applySelection(message.text);
    }
});

saveSettings.addEventListener("click", async () => {
    await chrome.storage.local.set({
        apiUrl: apiUrl.value.trim(),
        username: username.value.trim(),
        password: password.value
    });
});

translateBtn.addEventListener("click", async () => {
    const text = inputText.value.trim();
    setError("");
    resultBox.hidden = true;
    speakBtn.hidden = true;
    if (!text) {
        setError("Enter or select some text first.");
        return;
    }

    translateBtn.disabled = true;
    translateBtn.textContent = "Translating...";
    try {
        const settings = {
            apiUrl: apiUrl.value.trim(),
            username: username.value.trim(),
            password: password.value
        };
        const url = `${settings.apiUrl}?text=${encodeURIComponent(text)}`;
        const response = await fetch(url, {
            method: "GET",
            headers: {
                Username: settings.username,
                Password: settings.password
            }
        });
        const body = await response.json().catch(() => ({}));
        if (!response.ok) {
            throw new Error(body.error || `HTTP ${response.status}`);
        }
        resultText.textContent = body.translation || JSON.stringify(body);
        resultBox.hidden = false;
        speakBtn.hidden = false;
        speakBtn.onclick = () => {
            const utterance = new SpeechSynthesisUtterance(resultText.textContent);
            utterance.lang = "ar";
            utterance.rate = 0.9;
            speechSynthesis.speak(utterance);
        };
    } catch (error) {
        setError(error.message || "Cannot reach the WildFly API.");
    } finally {
        translateBtn.disabled = false;
        translateBtn.textContent = "Translate to Darija";
    }
});

loadSettings().then(consumePendingText);
