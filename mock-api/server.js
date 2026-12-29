const http = require('http');
const fs = require('fs');
const path = require('path');

const MOCK_DATA_DIR = path.join(__dirname, 'mock-data');

function loadMockData(filename) {
    return JSON.parse(fs.readFileSync(path.join(MOCK_DATA_DIR, filename), 'utf8'));
}

const server = http.createServer((req, res) => {
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
    res.setHeader('Content-Type', 'application/json');

    if (req.method === 'OPTIONS') {
        res.writeHead(204);
        res.end();
        return;
    }

    const url = new URL(req.url, `http://${req.headers.host}`);

    if (url.pathname === '/data/QjX6hB1ST2IDKaxB/users' || url.pathname === '/data/QjX6hB1ST2IDKaxB/') {
        const users = loadMockData('users.json');
        res.writeHead(200);
        res.end(JSON.stringify(users));
    } else if (url.pathname === '/data/QjX6hB1ST2IDKaxB/pemanfaatan') {
        const pemanfaatan = loadMockData('pemanfaatan.json');
        res.writeHead(200);
        res.end(JSON.stringify(pemanfaatan));
    } else {
        res.writeHead(404);
        res.end(JSON.stringify({ error: 'Not found' }));
    }
});

const PORT = 5000;
server.listen(PORT, '127.0.0.1', () => {
    console.log(`Mock API server running at http://127.0.0.1:${PORT}`);
});

module.exports = server;
