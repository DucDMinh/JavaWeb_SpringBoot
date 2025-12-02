
let stompClient = null;
let currentRoomId = null;

// ================== CONNECT WEBSOCKET ===================
function connectWS() {
    const socket = new SockJS('/ws-chat');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, () => {
        console.log("WebSocket connected!");
    });
}
connectWS();

// ================== LOAD ROOM LIST ===================
function loadRooms() {
    fetch('/api/admin/chat/rooms')
        .then(res => res.json())
        .then(rooms => {
            const list = document.getElementById("room-list");

            // Giữ tiêu đề đầu tiên
            list.innerHTML = `
                <div style="padding: 10px; font-weight: bold; border-bottom: 1px solid #ddd; background: #fafafa;">
                    Danh sách phòng chat
                </div>
            `;

            rooms.forEach(r => {
                let div = document.createElement("div");
                div.classList.add("room-item");
                div.innerText = "Room #" + r.id + " — " + r.username;
                div.onclick = () => openRoom(r.id, div);
                list.appendChild(div);
            });
        });
}
loadRooms();
setInterval(loadRooms, 5000);

// ================== OPEN ROOM ===================
function openRoom(roomId, element) {
    currentRoomId = roomId;

    // Active UI
    document.querySelectorAll(".room-item").forEach(i => i.classList.remove("active"));
    element.classList.add("active");

    // Subscribe WebSocket
    stompClient.subscribe("/topic/room/" + roomId, (msg) => {
        const data = JSON.parse(msg.body);
        addMsg(data.sender, data.message);
    });

    // Load messages history
    fetch("/api/admin/chat/messages/" + roomId)
        .then(res => res.json())
        .then(messages => {
            const chat = document.getElementById("chat-messages");
            chat.innerHTML = "";
            messages.forEach(m => addMsg(m.sender, m.message));
        });
}

// ================== ADD MESSAGE TO UI ===================
function addMsg(sender, msg) {
    const chat = document.getElementById("chat-messages");

    let div = document.createElement("div");
    div.classList.add(sender === "STAFF" ? "msg-staff" : "msg-customer");
    div.innerText = msg;

    chat.appendChild(div);
    chat.scrollTop = chat.scrollHeight;
}

// ================== STAFF SEND MESSAGE ===================
function sendStaffMsg() {
    const text = document.getElementById("msg-input").value.trim();
    if (!text || !currentRoomId) return;

    const payload = {
        roomId: currentRoomId,
        sender: "STAFF",
        message: text
    };

    stompClient.send("/app/send", {}, JSON.stringify(payload));
    document.getElementById("msg-input").value = "";
}
