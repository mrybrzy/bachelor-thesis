import React from 'react';
import { Modal, Button } from 'react-bootstrap';
import { useTranslation } from "react-i18next";

const LoggedOutModal = ({ isOpen, onClose }) => {
    const { t, ready } = useTranslation();
    if (!ready) return null;

    return (
        <Modal show={isOpen} onRequestClose={onClose} centered backdrop="static" keyboard={false}>
            <Modal.Header closeButton>
                <Modal.Title>{t('auth.sessionExpiredTitle')}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <p>{t('auth.sessionExpiredMessage')}</p>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="primary" onClick={onClose}>
                    {t('auth.okButton')}
                </Button>
            </Modal.Footer>
        </Modal>
    );
};

export default LoggedOutModal;
