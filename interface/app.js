// Myla Browser interface logic
// Built by MITHAIGHAR TOUFIQ

const appName = "Myla Browser";
const version = "1.0";
let darkMode = true;
let incognito = false;

function openBrowser(url) {
  const target = url.includes(".") ? "https://" + url : "https://www.google.com/search?q=" + encodeURIComponent(url);
  window.open(target, "_blank");
}

function searchWeb(query) {
  if (!query.trim()) return;
  openBrowser(query.trim());
}

function toggleTheme() {
  darkMode = !darkMode;
  document.body.style.background = darkMode ? "#050807" : "#ffffff";
  document.body.style.color = darkMode ? "#ffffff" : "#050807";
}

function toggleIncognito() {
  incognito = !incognito;
  console.log("Incognito:", incognito ? "ON - history not saved" : "OFF");
}

function autoTheme() {
  const hour = new Date().getHours();
  darkMode = hour >= 18 || hour < 6;
  document.body.style.background = darkMode ? "#050807" : "#ffffff";
}

autoTheme();
console.log(appName, "v" + version, "ready");
