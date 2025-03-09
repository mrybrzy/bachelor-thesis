import React, {useEffect, useState} from 'react';
import axios from 'axios';
import {Button, Modal, Spinner} from 'react-bootstrap';
import DialogModal from './DialogModal';
import FormComponent from "./FormComponent";

const CategoryItemModal = ({show, onHide}) => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [category, setCategory] = useState(null);

    useEffect(() => {
        if (!show) {
            return;
        }

        const token = localStorage.getItem('token');
        console.log(token)
        if (!token) {
            setError("No token found");
            setLoading(false);
            return;
        }

        const fetchItems = async () => { // todo fix so it shows default + author
            setLoading(true);
            try {
                const response = await axios.get('/api/category', {
                    headers: {
                        'Authorization': `Bearer ${token}`,
                    }
                });
                setItems(response.data);
                setError(null);
            } catch (error) {
                setError('Error fetching items. Please try again later.');
            } finally {
                setLoading(false);
            }
        };

        fetchItems()

        return () => {
            setItems([]);
            setError(null);
        };
    }, [show]);

    const convertToEmoji = (unicodeString) => { // todo decide use emoji or unicode
        if (!unicodeString) return '';

        const unicodeArray = unicodeString
            .split("\\u{")
            .filter(Boolean)
            .map(code => {
                const codePoint = parseInt(code.replace("}", ""), 16);
                return isNaN(codePoint) ? null : codePoint;
            })
            .filter(codePoint => codePoint !== null);

        if (unicodeArray.length === 0) {
            console.error("Invalid Unicode string or no valid code points");
            return '';
        }

        const emoji = String.fromCodePoint(...unicodeArray);
        return emoji;
    };

    const handleCategoryClick = (categoryId) => {
        setCategory(categoryId);
        console.log("Selected Category:", categoryId);
        onHide();
    };

    const [showModal, setShowModal] = useState(false);

    const handleShow = () => setShowModal(true);
    const handleClose = () => setShowModal(false);
    return (
        <Modal show={show} onHide={onHide} size="lg" centered>
            <Modal.Header closeButton className="d-flex justify-content-center align-items-center w-100">
                <div className="text-center w-100">
                    <Button variant="primary" onClick={handleShow}>
                        Create your own
                    </Button>
                    <DialogModal
                        show={showModal}
                        handleClose={handleClose}
                        modalBody={<FormComponent/>}
                    />
                </div>
            </Modal.Header>
            <Modal.Body>
                {loading && (
                    <div className="text-center">
                        <Spinner animation="border"/>
                    </div>
                )}

                {!loading && items?.length > 0 && (
                    items.map((item) => (
                        <div
                            key={item.id}
                            style={{
                                backgroundColor: item.color || "transparent",
                                padding: "10px",
                                margin: "5px 0",
                                borderRadius: "5px",
                                display: 'flex',
                                justifyContent: 'center',
                                alignItems: 'center',
                            }}
                            onClickCapture={() => handleCategoryClick(item.categoryId)}
                        >
                            <strong style={{marginRight: '10px'}}>{item.name}</strong>
                            <span>{convertToEmoji?.(item.emojiUnicodeRepresentation) || ""}</span>
                        </div>
                    ))
                )}

                {!loading && (!items || items.length === 0) && (
                    <div>No items found</div>
                )}
            </Modal.Body>
        </Modal>
    );
}

export default CategoryItemModal;
