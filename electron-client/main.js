const { app, BrowserWindow } = require('electron');
const path = require('path');

let mainWindow;

function ElectronMain() {
    mainWindow = new BrowserWindow({
        width: 800,
        height: 600,
        // webPreferences: {
        //     preload: path.join(__dirname, 'preload.js'), // Optional
        //     nodeIntegration: true, // For simpler development
        // },
    });

    // Load your app
    // mainWindow.loadFile('./index.html'); // Or load an API endpoint

    const appURL = "http://localhost:8080";

    mainWindow.loadURL(appURL);
}

app.whenReady().then(ElectronMain)

app.on('window-all-closed', () => {
    if (process.platform !== 'darwin') {
        app.quit();
    }
});