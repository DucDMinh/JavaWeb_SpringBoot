let stompClient = null;
let roomId = null;

function toggleChat() {
    const chatBox = document.getElementById("chat-box");

    if (chatBox.style.display === "none") {
        chatBox.style.display = "flex";
        initChatRoom();
    } else {
        chatBox.style.display = "none";
    }
}

// Tạo room khi mở chat
function initChatRoom() {
    if (roomId !== null) return;

    fetch('/api/chat/open', { method: 'POST' })
    .then(res => res.json())
    .then(room => {
        roomId = room.id;

        console.log("Room created: " + roomId);

        connectWebSocket();
    });
}

// Kết nối WebSocket
function connectWebSocket() {
    const socket = new SockJS('/ws-chat');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, () => {
        console.log("Connected WebSocket");

        stompClient.subscribe(`/topic/room/${roomId}`, (msg) => {
            const data = JSON.parse(msg.body);
            addMessageToBox(data.sender, data.message);
        });
    });
}

// Gửi tin nhắn
function sendMsg(event) {
    event.preventDefault();

    const text = document.getElementById("msg").value.trim();
    if (!text) return;

    const payload = {
        roomId: roomId,
        sender: "CUSTOMER",
        message: text
    };

    stompClient.send("/app/send", {}, JSON.stringify(payload));

    document.getElementById("msg").value = "";
}

// Hiển thị tin nhắn lên UI
function addMessageToBox(sender, message) {
    const chat = document.getElementById("chat-messages");

    const div = document.createElement("div");
    div.classList.add(sender === "CUSTOMER" ? "msg-customer" : "msg-staff");
    div.innerText = message;

    chat.appendChild(div);
    chat.scrollTop = chat.scrollHeight;
}
