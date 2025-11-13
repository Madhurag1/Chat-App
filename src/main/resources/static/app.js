let stompClient = null;
let username = null;
let roomId = "general";
let statusTimeoutId = null; // Track timeout for status

function handleLogin(event) {
    event.preventDefault();
    username = document.getElementById('nameInput').value.trim();
    
    if (!username) {
        alert('Please enter a name!');
        return;
    }

    document.getElementById('loginScreen').classList.add('hidden');
    document.getElementById('chatScreen').classList.remove('hidden');
    document.getElementById('userDisplay').textContent = username;

    connect();
    
    setTimeout(() => {
        document.getElementById('messageInput').focus();
    }, 100);
}

function connect() {
    console.log("🔄 Connecting to WebSocket...");
    
    let socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('✅ Connected: ' + frame.command);
        updateStatus("✅ Connected", true);
        
        // ✨ Hide status after 3 seconds
        if (statusTimeoutId) {
            clearTimeout(statusTimeoutId);
        }
        statusTimeoutId = setTimeout(() => {
            removeStatus();
        }, 3000);
        
        stompClient.subscribe('/topic/public', function(message) {
            let msg = JSON.parse(message.body);
            displayMessage(msg);
        });
        
        sendJoinMessage();
    }, function(error) {
        console.error('❌ Connection error:', error);
        updateStatus("❌ Connection failed. Retrying...", false);
        setTimeout(connect, 3000);
    });
}

function sendJoinMessage() {
    if (stompClient && stompClient.connected) {
        let message = {
            sender: username,
            content: username + " joined the chat",
            roomId: roomId
        };
        stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(message));
    }
}

function displayMessage(message) {
    let container = document.getElementById('messagesContainer');
    
    let connectingMsg = container.querySelector('.status');
    if (connectingMsg && connectingMsg.textContent.includes('Connecting')) {
        connectingMsg.remove();
    }
    
    let messageDiv = document.createElement('div');
    messageDiv.className = 'message ' + (message.sender === username ? 'sent' : 'received');
    
    let senderDiv = document.createElement('div');
    senderDiv.className = 'message-sender';
    senderDiv.textContent = message.sender;
    
    let contentDiv = document.createElement('div');
    contentDiv.className = 'message-content';
    contentDiv.textContent = message.content;
    
    messageDiv.appendChild(senderDiv);
    messageDiv.appendChild(contentDiv);
    container.appendChild(messageDiv);
    
    container.scrollTop = container.scrollHeight;
    
    console.log('📨 Message from ' + message.sender + ': ' + message.content);
}

function updateStatus(text, connected) {
    let statusDiv = document.querySelector('.status');
    if (!statusDiv) {
        statusDiv = document.createElement('div');
        statusDiv.className = 'status';
        document.getElementById('messagesContainer').appendChild(statusDiv);
    }
    statusDiv.textContent = text;
    statusDiv.className = 'status ' + (connected ? 'connected' : 'disconnected');
}

// ✨ NEW FUNCTION: Remove status message
function removeStatus() {
    let statusDiv = document.querySelector('.status');
    if (statusDiv && statusDiv.textContent.includes('Connected')) {
        statusDiv.style.animation = 'fadeOut 0.5s ease-out forwards';
        setTimeout(() => {
            if (statusDiv) {
                statusDiv.remove();
            }
        }, 500);
    }
}

// Send message on button click
document.addEventListener('DOMContentLoaded', function() {
    document.getElementById('sendBtn').onclick = function() {
        let input = document.getElementById('messageInput');
        let text = input.value.trim();
        
        if (text && stompClient && stompClient.connected) {
            let message = {
                sender: username,
                content: text,
                roomId: roomId
            };
            
            console.log("📤 Sending message...", message);
            stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(message));
            input.value = '';
            input.focus();
        } else if (!stompClient || !stompClient.connected) {
            alert('⚠️ Not connected to server');
        }
    };

    document.getElementById('messageInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            document.getElementById('sendBtn').click();
        }
    });
});

function logout() {
    if (confirm('Are you sure you want to logout?')) {
        if (stompClient) {
            stompClient.disconnect();
        }
        if (statusTimeoutId) {
            clearTimeout(statusTimeoutId);
        }
        username = null;
        document.getElementById('messagesContainer').innerHTML = '';
        document.getElementById('messageInput').value = '';
        document.getElementById('nameInput').value = '';
        document.getElementById('chatScreen').classList.add('hidden');
        document.getElementById('loginScreen').classList.remove('hidden');
        document.getElementById('nameInput').focus();
    }
}
