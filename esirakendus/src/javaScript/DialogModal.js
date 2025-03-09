import React from 'react';
import {Button, Modal} from 'react-bootstrap';

export const DialogModal = ({show, handleClose, modalTitle, modalBody, modalFooter}) => {
    // todo it cant be dialog if it is already modal, maybe do all other elements modals so it will not need passing
    return (
        <Modal show={show} onHide={handleClose}>
            <Modal.Header closeButton>
                <Modal.Title>{modalTitle}</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {modalBody}
            </Modal.Body>
            <Modal.Footer>
                {modalFooter || (
                    <Button variant="secondary" onClick={handleClose}>
                        Close
                    </Button>
                )}
            </Modal.Footer>
        </Modal>
    );
};

export default DialogModal;
