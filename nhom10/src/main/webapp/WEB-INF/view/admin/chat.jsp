<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <title>Admin Chat</title>

    <!-- Bootstrap -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- FontAwesome -->
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"/>

    <!-- SockJS + STOMP -->
    <script src="https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/stomp.js/2.3.3/stomp.min.js"></script>

    <style>
        body {
            margin: 0;
            background: #f5f7fb;
            font-family: Arial;
        }

        /* CHỈNH LẠI NAVBAR CHO CHUẨN */
        .navbar {
            height: 56px;
        }

        #chat-container {
            display: flex;
            height: calc(100vh - 56px);
            overflow: hidden;
        }

        /* Sidebar trái */
        #room-list {
            width: 28%;
            background: #fff;
            border-right: 1px solid #ddd;
            overflow-y: auto;
        }

        .room-item {
            padding: 14px;
            cursor: pointer;
            border-bottom: 1px solid #eee;
            transition: .2s;
        }

        .room-item:hover {
            background: #eef3ff;
        }

        .room-item.active {
            background: #dce6ff;
            font-weight: bold;
        }

        /* Khung chat bên phải */
        #chat-area {
            flex: 1;
            display: flex;
            flex-direction: column;
            background: #fafafa;
        }

        #chat-messages {
            flex: 1;
            padding: 20px;
            overflow-y: auto;
        }

        .msg-customer {
            background: #e1e1e1;
            padding: 10px 14px;
            display: inline-block;
            max-width: 60%;
            border-radius: 10px;
            margin: 8px 0;
        }

        .msg-staff {
            background: #4a8dff;
            padding: 10px 14px;
            color: #fff;
            display: inline-block;
            max-width: 60%;
            border-radius: 10px;
            margin: 8px 0;
            margin-left: auto;
        }

        #send-box {
            padding: 12px;
            background: #fff;
            border-top: 1px solid #ddd;
            display: flex;
        }
        /* Tin nhắn của khách hàng (bên trái) */
.msg-customer {
    background: #e6e6e6;
    color: #333;
    padding: 10px 14px;
    border-radius: 14px 14px 14px 4px;
    display: inline-block;
    max-width: 60%;
    margin: 6px 0;
    align-self: flex-start;
}

/* Tin nhắn của admin/staff (bên phải) */
.msg-staff {
    background: #4a8dff;
    color: white;
    padding: 10px 14px;
    border-radius: 14px 14px 4px 14px;
    display: inline-block;
    max-width: 60%;
    margin: 6px 0;
    align-self: flex-end;
}

/* Khung chứa tin nhắn phải là flex dạng cột */
#chat-messages {
    display: flex;
    flex-direction: column;
    padding: 20px;
    overflow-y: auto;
}

    </style>

</head>

<body class="sb-nav-fixed">

<!-- =================== NAVBAR =================== -->
<nav class="navbar navbar-expand navbar-dark bg-dark px-3">

    <a class="navbar-brand ps-3" href="/admin">
            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                class="feather feather-box align-middle">
                <path
                    d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z">
                </path>
                <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                <line x1="12" y1="22.08" x2="12" y2="12"></line>
            </svg>
            <span class="align-middle">CellWorld</span>
        </a>

    <div class="ms-auto">
        <ul class="navbar-nav">

            <li class="nav-item dropdown">
                <a class="nav-link dropdown-toggle d-flex align-items-center" href="#" role="button"
                   data-bs-toggle="dropdown">

                    <img src="${env}/admin/images/user/user/${sessionScope.avatar}"
                         class="rounded-circle me-2" width="35" height="35">

                    <span class="text-light">${sessionScope.fullName}</span>
                </a>

                <ul class="dropdown-menu dropdown-menu-end shadow">
                    <li><a class="dropdown-item" href="#">Profile</a></li>

                    <li><hr class="dropdown-divider"></li>

                    <li>
                        <form action="/logout" method="post">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <button class="dropdown-item">Sign out</button>
                        </form>
                    </li>
                </ul>
            </li>

        </ul>
    </div>

</nav>
<!-- ================= END NAVBAR ================= -->

<!-- =================== CHAT LAYOUT =================== -->
<div id="chat-container">

    <!-- DANH SÁCH PHÒNG CHAT -->
    <div id="room-list">
        <div class="fw-bold p-2 border-bottom bg-light">Danh sách phòng chat</div>
    </div>

    <!-- KHUNG CHAT -->
    <div id="chat-area">
        <div id="chat-messages"></div>

        <div id="send-box">
            <input id="msg-input" class="form-control" placeholder="Nhập tin nhắn...">
            <button class="btn btn-primary ms-2" onclick="sendStaffMsg()">Gửi</button>
        </div>
    </div>
</div>

<!-- Bootstrap JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>

<script>
    let stompClient = null;
    let currentRoomId = null;

    function connectWS() {
        const socket = new SockJS('/ws-chat');
        stompClient = Stomp.over(socket);

        stompClient.connect({}, () => {
            console.log("WebSocket connected");
        });
    }
    connectWS();

    // Load room list
    function loadRooms() {
        fetch('/api/admin/chat/rooms')
            .then(res => res.json())
            .then(rooms => {
                const list = document.getElementById("room-list");
                list.innerHTML = `
                    <div class='fw-bold p-2 border-bottom bg-light'>Danh sách phòng chat</div>
                `;

                rooms.forEach(r => {
                    let div = document.createElement("div");
                    div.classList.add("room-item");
                    div.innerText = "Room #" + r.id + " - " + r.username;
                    div.onclick = () => openRoom(r.id, div);

                    list.appendChild(div);
                });
            });
    }
    loadRooms();
    setInterval(loadRooms, 5000);

    function openRoom(roomId, element) {
        currentRoomId = roomId;

        document.querySelectorAll(".room-item").forEach(item =>
            item.classList.remove("active")
        );
        element.classList.add("active");

        stompClient.subscribe("/topic/room/" + roomId, msg => {
            const data = JSON.parse(msg.body);
            addMsg(data.sender, data.message);
        });

        fetch("/api/admin/chat/messages/" + roomId)
            .then(res => res.json())
            .then(messages => {
                const chat = document.getElementById("chat-messages");
                chat.innerHTML = "";

                messages.forEach(m => addMsg(m.sender, m.message));
            });
    }

    function addMsg(sender, msg) {
        const chat = document.getElementById("chat-messages");

        let div = document.createElement("div");
        div.classList.add(sender === "STAFF" ? "msg-staff" : "msg-customer");
        div.innerText = msg;

        chat.appendChild(div);
        chat.scrollTop = chat.scrollHeight;
    }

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
</script>

</body>
</html>
