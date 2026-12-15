const axios = require('axios');

async function connectToBackend() {
    try {
        const response = await axios.get('http://localhost:8080');
        document.body.innerHTML += `<p>Backend Response: ${response.data}</p>`;
    } catch (error) {
        console.error('Error connecting to backend:', error);
    }
}

connectToBackend().then(() => console.log("test"));
