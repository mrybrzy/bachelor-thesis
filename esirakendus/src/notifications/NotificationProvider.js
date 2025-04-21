import React, {createContext, useContext, useEffect, useState} from 'react';
import {Client} from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import {toast} from 'react-toastify';
import {deleteRequest, getRequest, getUser, postRequest} from '../authentication/Auth';
import {getTranslationValues} from './NotificationListPage';
import {useTranslation} from 'react-i18next';

const NotificationContext = createContext();

export const useNotifications = () => useContext(NotificationContext);

export const NotificationProvider = ({children}) => {
    const [notifications, setNotifications] = useState([]);
    const [userEmail, setUserEmail] = useState(null);
    const [isConnected, setIsConnected] = useState(false);
    const [isLoading, setIsLoading] = useState(true);
    const {t} = useTranslation();

    const unreadCount = notifications.filter(n => !n.read).length;
    useEffect(() => {
        const fetchUser = async () => {
            try {
                const email = await getUser();
                if (email) setUserEmail(email);
            } catch (err) {
                console.error("Failed to get user email", err);
            }
        };
        fetchUser();
    }, []);

    useEffect(() => {
        if (!userEmail) return;

        const fetchNotifications = async () => {
            try {
                const res = await getRequest('/api/notifications');
                setNotifications(res.data.reverse());
                setIsLoading(false);
            } catch (err) {
                console.error('Failed to fetch notifications', err);
                setIsLoading(false);
            }
        };
        fetchNotifications();
    }, [userEmail]);

    useEffect(() => {
        if (!userEmail) return;

        const stompClient = new Client({
            webSocketFactory: () => new SockJS("/ws"),
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,

            onConnect: () => {
                setIsConnected(true);
                stompClient.subscribe('/user/queue/notifications', (message) => {
                    try {
                        const notification = JSON.parse(message.body);
                        setNotifications(prev => [notification, ...prev]);

                        const values = getTranslationValues(notification, t);
                        toast.info(`🔔 ${t(`notification.${notification.type}`, values)}`);
                    } catch (e) {
                        console.error('Failed to parse notification', e);
                    }
                });
            },
            onDisconnect: () => setIsConnected(false),
            onWebSocketError: (error) => {
                console.error('WebSocket error:', error);
                toast.error('Realtime connection failed');
            }
        });

        stompClient.activate();

        return () => stompClient.deactivate();
    }, [userEmail, t]);

    const markAllAsRead = async () => {
        const unreadIds = notifications
            .filter(n => !n.read)
            .map(n => n.notificationId);

        if (unreadIds.length === 0) return;

        try {
            await postRequest('/api/notifications/mark-all-read', unreadIds);
            setNotifications(prev =>
                prev.map(n => unreadIds.includes(n.notificationId) ? {...n, read: true} : n)
            );
        } catch (err) {
            console.error('Error marking as read:', err);
        }
    };
    const deleteAllNotifications = async () => {
        try {
            const response = await deleteRequest('/api/notifications');
            if (response.status === 200) {
                setNotifications([]);
            }
        } catch (err) {
        }
    };

    if (isLoading) return <div>Loading...</div>;

    return (
        <NotificationContext.Provider value={{
            notifications,
            isConnected,
            markAllAsRead,
            deleteAllNotifications,
            unreadCount
        }}>
            {children}
        </NotificationContext.Provider>
    );
};