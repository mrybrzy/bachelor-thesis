import React, {useEffect} from 'react';
import {useNotifications} from './NotificationProvider';
import {ToastContainer} from 'react-toastify';
import {useTranslation} from 'react-i18next';
import {Alert} from 'react-bootstrap';
import 'react-toastify/dist/ReactToastify.css';

export const getTranslationValues = (notification, t) => {
    const category = notification.budget?.category;
    const categoryName = category?.name ?? 'Unknown Category';
    const categoryId = category?.categoryId;

    const editor = notification.actionUserEmail ?? 'Unknown User';
    const timestamp = formatLocalDateTime(notification.createdAt) ?? 'Unknown Time';
    const budget = t(`category.${categoryId}`, {defaultValue: categoryName});

    switch (notification.type) {
        case 'userAdded':
        case 'userDeleted':
            return {
                user: notification.userEmail ?? 'Unknown User',
                budget,
                editor,
                timestamp
            };
        case 'transactionAdded':
        case 'transactionDeleted':
            return {
                amount: notification.amount ?? 0,
                budget,
                editor,
                timestamp
            };
        case 'budgetUnder':
        case 'budgetOver':
            return {
                amount: notification.amount ?? 0,
                budget
            }
        default:
            return {
                budget,
                editor,
                timestamp
            };
    }
};


const formatLocalDateTime = (datetimeStr) => {
    const date = new Date(datetimeStr);
    const pad = (n) => n.toString().padStart(2, '0');
    return `${pad(date.getHours())}.${pad(date.getMinutes())} ${pad(date.getDate())}.${pad(date.getMonth() + 1)}.${date.getFullYear().toString().slice(-2)}`;
};

const NotificationsListPage = () => {
    const {notifications, markAllAsRead} = useNotifications();
    const {t} = useTranslation();

    useEffect(() => {
        markAllAsRead();
    }, [markAllAsRead]);

    return (
        <div className="p-4">
            <ToastContainer/>
            <h2 className="text-xl font-bold mb-4">{t('notification.notifications')}</h2>
            {notifications.length === 0 ? (
                <div className="text-gray-500">{t('noNotifications', 'No notifications yet.')}</div>
            ) : (
                <div className="space-y-2">
                    {notifications.map((n) => (
                        <Alert
                            key={n.notificationId}
                            variant={n.read ? 'light' : 'primary'}
                            className={`mb-2 notification-alert ${n.read ? 'read' : 'unread'}`}
                            style={{
                                transition: 'background-color 5s ease',
                                backgroundColor: n.read ? '#f8f9fa' : '#629edf',
                            }}
                        >
                            <div className="text-sm">
                                {t(`notification.${n.type}`, getTranslationValues(n, t))}
                            </div>
                        </Alert>
                    ))}
                </div>
            )}
        </div>
    );
};
export default NotificationsListPage;