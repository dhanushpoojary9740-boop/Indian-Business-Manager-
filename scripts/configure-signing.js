const fs = require("fs");

const gradlePath = "android/app/build.gradle";
let gradle = fs.readFileSync(gradlePath, "utf8");

const runNumber = parseInt(process.env.GITHUB_RUN_NUMBER || "1", 10);

// 1. Increment versionCode & versionName so Android installs updates over existing app without uninstalling
gradle = gradle.replace(/versionCode\s+\d+/, `versionCode ${runNumber}`);
gradle = gradle.replace(/versionName\s+"[^"]+"/, `versionName "1.0.${runNumber}"`);

// 2. Inject release signingConfigs using GitHub Secrets
const signingBlock = `    signingConfigs {
        release {
            storeFile file("release.keystore")
            storePassword System.getenv("KEYSTORE_PASSWORD")
            keyAlias System.getenv("KEY_ALIAS")
            keyPassword System.getenv("KEY_PASSWORD")
        }
    }
    buildTypes {`;

if (!gradle.includes("signingConfigs")) {
  gradle = gradle.replace(/\s*buildTypes\s*\{/, `\n${signingBlock}`);
}

if (!gradle.includes("signingConfig signingConfigs.release")) {
  gradle = gradle.replace(
    /release\s*\{/,
    `release {\n            signingConfig signingConfigs.release`
  );
}

fs.writeFileSync(gradlePath, gradle, "utf8");
console.log(`Configured Android release signing with versionCode=${runNumber} (v1.0.${runNumber}).`);
