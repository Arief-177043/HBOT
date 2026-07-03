import { useEffect, useRef } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useQueryClient } from '@tanstack/react-query';

export function useWebSocket() {
  const clientRef = useRef<Client | null>(null);
  const queryClient = useQueryClient();

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) return;

    const client = new Client({
      webSocketFactory: () => new SockJS('/api/ws') as unknown as WebSocket,
      reconnectDelay: 5000,
      debug: () => {},
      onConnect: () => {
        client.subscribe('/topic/dashboard', () => {
          queryClient.invalidateQueries({ queryKey: ['dashboard'] });
        });
        client.subscribe('/topic/beds', () => {
          queryClient.invalidateQueries({ queryKey: ['beds'] });
          queryClient.invalidateQueries({ queryKey: ['layout'] });
        });
        client.subscribe('/topic/activity', () => {
          queryClient.invalidateQueries({ queryKey: ['dashboard'] });
        });
      },
    });

    client.activate();
    clientRef.current = client;

    return () => {
      client.deactivate();
      clientRef.current = null;
    };
  }, [queryClient]);
}
