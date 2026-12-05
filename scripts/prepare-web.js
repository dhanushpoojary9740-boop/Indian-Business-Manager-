const fs = require("fs");
const path = require("path");

function copyRecursive(src, dest) {
  const stat = fs.statSync(src);
  if (stat.isDirectory()) {
    fs.mkdirSync(dest, { recursive: true });
    for (const item of fs.readdirSync(src)) {
      copyRecursive(path.join(src, item), path.join(dest, item));
    }
  } else {
    fs.copyFileSync(src, dest);
  }
}

fs.rmSync("www", { recursive: true, force: true });
fs.mkdirSync("www", { recursive: true });

copyRecursive("index.html", path.join("www", "index.html"));
copyRecursive("css", path.join("www", "css"));
copyRecursive("js", path.join("www", "js"));

console.log("Prepared www/ bundle for Capacitor Android build.");
