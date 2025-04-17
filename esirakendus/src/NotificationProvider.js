import React, {createContext, useContext, useEffect, useState} from 'react';
import {Client} from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import {toast} from 'react-toastify';
import {getRequest, getUser} from './Auth';

const NotificationContext = createContext();

export const useNotifications = () => useContext(NotificationContext);

export const NotificationProvider = ({children}) => {
    const [notifications, setNotifications] = useState([]);
    const [userEmail, setUserEmail] = useState(null);

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const email = await getUser();
                if (email) setUserEmail(email);
            } catch (err) {
                console.error("Failed to get user email for notifications", err);
            }
        };
        fetchUser();
    }, []);

    useEffect(() => {
        if (!userEmail) return;

        const fetchNotifications = async () => {
            try {
                const res = await getRequest('/api/notifications');
                const reversed = res.data.reverse();
                setNotifications(reversed);
            } catch (err) {
                console.error('Failed to fetch existing notifications', err);
            }
        };
        fetchNotifications();
    }, [userEmail]);

    useEffect(() => {
        if (!userEmail) return;

        const stompClient = new Client({
            webSocketFactory: () => new SockJS('http://localhost:8080/ws'), //todo
            reconnectDelay: 5000,
            onConnect: () => {
                console.log('✅ WebSocket connected');
                stompClient.subscribe('/user/queue/notifications', message => {
                    try {
                        const notification = JSON.parse(message.body);
                        console.log('📥 New notification:', notification);
                        setNotifications(prev => [notification, ...prev]);
                        toast.info(`🔔 ${notification.message}`);
                    } catch (e) {
                        console.error('❌ Failed to parse notification', e);
                    }
                });
            },
            onWebSocketError: error => console.error('❌ WebSocket error:', error),
            onStompError: frame => console.error('❌ STOMP error:', frame)
        });

        stompClient.activate();

        return () => {
            stompClient.deactivate();
            console.log('❌ WebSocket disconnected');
        };
    }, [userEmail]);

    return (
        <NotificationContext.Provider value={{notifications}}>
            {children}
        </NotificationContext.Provider>
    );
};
