import React from "react";
import {useTranslation} from "react-i18next";
import {Button, Card, Modal} from "react-bootstrap";
import {formatDate} from "../authentication/Auth";

const ConfirmDeleteModal = ({show, onClose, onConfirm, transaction, i18n}) => {
    const {t, ready} = useTranslation();

    if (!ready || !transaction) return null;

    return (
        <Modal show={show} onHide={onClose} size="lg" centered>
            <Modal.Header closeButton>
                <Modal.Title>{t('transaction.confirmDeleteTitle') || 'Delete Transaction'}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <p>{t('transaction.confirmDeleteMessage') || 'Are you sure you want to delete this transaction?'}</p>

                <Card className="mb-3 shadow-sm">
                    <Card.Body>
                        <Card.Title>
                            {transaction.description || t('transaction.noDescription')}
                        </Card.Title>
                        <Card.Text>
                            <strong>{t('transaction.amount')}:</strong> {transaction.amount}€ <br/>
                            <strong>{t('transaction.createdBy')}:</strong> {transaction.userEmail}<br/>
                            <strong>{t('transaction.createdOn')}:</strong> {formatDate(transaction.createdAt, i18n.language)}
                        </Card.Text>
                    </Card.Body>
                </Card>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick={onClose}>
                    {t('transaction.cancel') || 'Cancel'}
                </Button>
                <Button variant="danger" onClick={onConfirm}>
                    {t('transaction.delete') || 'Delete'}
                </Button>
            </Modal.Footer>
        </Modal>
    );
};

export default ConfirmDeleteModal;
