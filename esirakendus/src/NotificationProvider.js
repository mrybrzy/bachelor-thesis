import React, {createContext, useContext, useEffect, useState} from 'react';
import {Client} from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import {toast} from 'react-toastify';
import {getRequest, getUser, postRequest} from './Auth';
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
                setIsLoading(false);
            } catch (err) {
                console.error('Failed to fetch existing notifications', err);
                setIsLoading(false);
            }
        };
        fetchNotifications();
    }, [userEmail]);

    useEffect(() => {
        if (!userEmail) return;
        const backendUrl = process.env.REACT_APP_API_URL;
        const stompClient = new Client({
            webSocketFactory: () => new SockJS(`${backendUrl}/ws`),
            reconnectDelay: 5000,
            onConnect: () => {
                setIsConnected(true);

                stompClient.subscribe('/user/queue/notifications', message => {
                    try {
                        const notification = JSON.parse(message.body);
                        setNotifications(prev => [notification, ...prev]);

                        const values = getTranslationValues(notification, t);
                        const formattedText = t(`notification.${notification.type}`, values);
                        toast.info(`🔔 ${formattedText}`);
                    } catch (e) {
                        console.error('❌ Failed to parse notification', e);
                    }
                });
            },
            onDisconnect: () => {
                setIsConnected(false);
            },
            onWebSocketError: error => console.error('❌ WebSocket error:', error),
            onStompError: frame => console.error('❌ STOMP error:', frame)
        });

        stompClient.activate();

        return () => {
            stompClient.deactivate();
            setIsConnected(false);
        };
    }, [userEmail, t]);

    const markAllAsRead = async () => {
        const unreadNotifications = notifications.filter(n => !n.read);
        const unreadIds = unreadNotifications.map(n => n.notificationId);

        if (unreadIds.length === 0) return;

        try {
            const response = await postRequest('/api/notifications/mark-all-read', unreadIds);

            if (response.data) {
                setNotifications(prev =>
                    prev.map(notification => ({
                        ...notification,
                        read: unreadIds.includes(notification.notificationId) ? true : notification.read
                    }))
                );
            } else {
                setNotifications(prev =>
                    prev.map(notification => ({
                        ...notification,
                        read: true
                    }))
                );
            }
        } catch (err) {
            console.error('Error marking notifications as read:', err);
        }
    };

    const contextValue = {
        notifications,
        setNotifications,
        isConnected,
        markAllAsRead,
        unreadCount,
    };

    if (isLoading) return <div className="p-4 text-gray-500">Loading notifications...</div>;

    return (
        <NotificationContext.Provider value={contextValue}>
            {children}
        </NotificationContext.Provider>
    );
};