import React, {useEffect, useState} from 'react';
import {useNotifications} from './NotificationProvider';
import {ToastContainer} from 'react-toastify';
import {useTranslation} from 'react-i18next';
import {Alert, Button, Container} from 'react-bootstrap';
import 'react-toastify/dist/ReactToastify.css';

export const getTranslationValues = (notification, t) => {
    const category = notification.budget?.category;
    const categoryName = category?.name ?? 'Unknown Category';
    const categoryId = category?.categoryId;

    const editor = notification.actionUserEmail ?? 'Unknown User';
    const timestamp = formatLocalDateTime(notification.createdAt) ?? 'Unknown Time';
    const budget = t(`category.${categoryId}`, {defaultValue: categoryName});

    const isSavingReached = (notification.type === 'savingUnder' || notification.type === 'savingOver') &&
        (notification.amount === 0);

    const correctedType = isSavingReached ? 'savingReached' : notification.type;

    const values = {
        ...(correctedType === 'userAdded' || correctedType === 'userDeleted' ? {
            user: notification.userEmail ?? 'Unknown User',
            budget,
            editor,
            timestamp
        } : null),
        ...(correctedType === 'transactionAdded' || correctedType === 'transactionDeleted' ? {
            amount: notification.amount ?? 0,
            budget,
            editor,
            timestamp
        } : null),
        ...(correctedType === 'savingReached' ? {
            budget
        } : null),
        ...(['expenseUnder', 'expenseOver', 'savingUnder', 'savingOver'].includes(correctedType) ? {
            amount: notification.amount ?? 0,
            budget,
            editor,
            timestamp
        } : null),
        ...(!['userAdded', 'userDeleted', 'transactionAdded', 'transactionDeleted',
            'savingReached', 'expenseUnder', 'expenseOver', 'savingUnder', 'savingOver'].includes(correctedType) ? {
            budget,
            editor,
            timestamp
        } : null)
    };

    return {
        type: correctedType,
        values
    };
};


const formatLocalDateTime = (datetimeStr) => {
    const date = new Date(datetimeStr);
    const pad = (n) => n.toString().padStart(2, '0');
    return `${pad(date.getHours())}.${pad(date.getMinutes())} ${pad(date.getDate())}.${pad(date.getMonth() + 1)}.${date.getFullYear().toString().slice(-2)}`;
};

const NotificationsListPage = () => {
    const {notifications, markAllAsRead, deleteAllNotifications} = useNotifications();
    const {t} = useTranslation();
    const [visibleNotifications, setVisibleNotifications] = useState([]);
    const [fadingNotifications, setFadingNotifications] = useState(new Set());
    const [isDeleting, setIsDeleting] = useState(false);

    const handleDeleteAllNotifications = () => {
        setIsDeleting(true);
        const interval = setInterval(() => {
            setVisibleNotifications((prevNotifications) => {
                const newNotifications = [...prevNotifications];
                if (newNotifications.length > 0) {
                    const notificationId = newNotifications[0].notificationId;
                    setFadingNotifications((prevFading) => {
                        const newFading = new Set(prevFading);
                        newFading.add(notificationId);
                        return newFading;
                    });
                    newNotifications.shift();
                }
                return newNotifications;
            });
        }, 500);

        setTimeout(() => {
            clearInterval(interval);
            deleteAllNotifications();
            setIsDeleting(false);
        }, 1000 * visibleNotifications.length);

    };

    useEffect(() => {
        setVisibleNotifications(notifications);
        markAllAsRead();
    }, [notifications, markAllAsRead]);

    return (
        <Container>
            <div className="p-4">
                <ToastContainer/>
                <div className="d-flex justify-content-between align-items-center mb-4">
                    <h2 className="text-xl font-bold">{t('notification.notifications')}</h2>
                    {notifications.length > 0 && (
                        <Button
                            onClick={handleDeleteAllNotifications}
                            variant="danger"
                            disabled={isDeleting}
                        >
                            {t('deleteAll', 'Delete All')}
                        </Button>
                    )}
                </div>
                {visibleNotifications.length === 0 ? (
                    <div className="text-muted">{t('noNotifications', 'No notifications yet.')}</div>
                ) : (
                    <div className="space-y-2">
                        {visibleNotifications.map((n) => (
                            <Alert
                                key={n.notificationId}
                                variant={n.read ? 'light' : 'primary'}
                                className={`mb-2 notification-alert ${n.read ? 'read' : 'unread'} ${fadingNotifications.has(n.notificationId) ? 'fade-out' : ''}`}
                                style={{
                                    transition: 'background-color 5s ease',
                                    backgroundColor: n.read ? '#f8f9fa' : '#629edf',
                                    opacity: fadingNotifications.has(n.notificationId) ? 0 : 1,
                                }}
                            >
                                <div className="text-sm">
                                    {(() => {
                                        const {type, values} = getTranslationValues(n, t);
                                        return t(`notification.${type}`, values);
                                    })()}
                                </div>
                            </Alert>
                        ))}
                    </div>
                )}
            </div>
        </Container>
    );
};
export default NotificationsListPage;