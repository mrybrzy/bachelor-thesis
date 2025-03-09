import React, {useState} from 'react';
import {Button, Modal} from 'react-bootstrap';
import ItemModal from "./ItemModal";

export const DialogModal = () => {
    const [show, setShow] = useState(false);
    const handleClose = () => setShow(false);
    const handleShow = () => setShow(true);

    return (
        <div>
            <Button variant="primary" onClick={handleShow}>
                Open Modal
            </Button>
            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Dialog Title</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    This is a simple dialog created with React Bootstrap.
                    <ItemModal/>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={handleClose}>
                        Close
                    </Button>
                    <Button variant="primary" onClick={handleClose}>
                        Save Changes
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
}

export default DialogModal;
