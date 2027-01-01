import { Client } from "@stomp/stompjs";

export const connectNotifications = (onNotification) => {
  const token = sessionStorage.getItem("accessToken");

  if (!token) {
    return () => {};
  }

  const backendUrl =
    import.meta.env.VITE_BACKEND_URL?.replace(/\/+$/, "") ||
    window.location.origin;

  const websocketUrl = new URL("/ws", backendUrl);

  websocketUrl.protocol = websocketUrl.protocol === "https:" ? "wss:" : "ws:";

  const brokerURL = websocketUrl.toString();

  const client = new Client({
    brokerURL,

    connectHeaders: {
      Authorization: `Bearer ${token}`,
    },

    reconnectDelay: 5000,

    connectionTimeout: 10000,

    heartbeatIncoming: 0,

    heartbeatOutgoing: 0,
  });

  client.onConnect = () => {
    console.log("WebSocket connected");

    client.subscribe(
      "/user/queue/notifications",

      () => {
        console.log("WebSocket notification received");

        onNotification();
      },
    );

    onNotification();
  };

  client.onStompError = () => {
    console.error("STOMP connection error");
  };

  client.onWebSocketClose = () => {
    console.log("WebSocket disconnected");
  };

  client.onWebSocketError = () => {
    console.error("WebSocket connection error");
  };

  client.activate();

  return () => {
    void client.deactivate();
  };
};
