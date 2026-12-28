# Foxapult
Aka why do so many Android TV launchers not have these features?

---
## What is this?
I want to like LineageOS's Catapult launcher, its well built, small and too the point. But like most android TV launchers, it does not let you set a custom wallpaper.

So I forked it and bolted that on, along with Custom Text Colors, to address unreadable text if you set a wallpaper that makes white text unreadable.

## How to use
Should work just as normal Catapult does. To access the new features, navigate to the notification bell icon in the top right, then in the slide out popup, select the puzzle-piece button. This will open the settings page for Foxapult, allowing access to the new options. You can also open this page from the puzzle piece icon in the favorites row, next to the "Modify Channels" button.

## Android Support
Tested on Android 16, the build.gradle file suggests it might run on Android 12, based on the MinSDK setting, but I have not personally tested it.

## Default Fox Image
Credits for this image can be found in the assets/credits.txt file, and in a button in the settings ui.

## Inspiration
This project was mostly inspired by [leanback on fire](https://github.com/tsynik/LeanbackLauncher) which is the only other lightweight Android TV launcher that lets you set custom backgrounds. It doesn't have all the fancy features that catapult does however.