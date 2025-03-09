import React, { useState } from 'react';
import { Button, Modal } from 'react-bootstrap';

export const DialogModal = ({ show, handleClose, modalTitle, modalBody, modalFooter }) => {
    return (
        <Modal show={show} onHide={handleClose}>
            <Modal.Header closeButton>
                <Modal.Title>{modalTitle}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {modalBody || "This is a simple dialog created with React Bootstrap."}
            </Modal.Body>
        </Modal>
    );
};

export default DialogModal;
