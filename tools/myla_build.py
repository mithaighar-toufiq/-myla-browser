# Myla Browser v1.0 - build helper
# Built by MITHAIGHAR TOUFIQ

PROJECT = "Myla Browser"
VERSION = "1.0"
PACKAGE = "com.tousi.mylapassenger"

FEATURES = [
    "Glitch intro",
    "Browser with web search",
    "Voice search",
    "Pinned sites and recent sites",
    "Translate: Hindi, Telugu, English, Urdu, Malayalam",
    "Night brightness",
    "Incognito mode",
    "Auto theme: day light, night dark",
    "Android Auto main screen, parked only",
]

def check_project():
    print(f"{PROJECT} v{VERSION}")
    print(f"Package: {PACKAGE}")
    print("Requirements: Android 15+ phone, Android Auto, Unknown sources ON")
    print("Safety: parked only, handbrake on")

def show_features():
    print("\nFeatures:")
    for feature in FEATURES:
        print(f" - {feature}")

def main():
    check_project()
    show_features()
    print("\nBuilt by MITHAIGHAR TOUFIQ")

if __name__ == "__main__":
    main()
