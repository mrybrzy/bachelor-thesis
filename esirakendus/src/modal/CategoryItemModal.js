import React, {useEffect, useState} from 'react';
import axios from 'axios';
import {Button, Modal, Spinner} from 'react-bootstrap';
import CategoryCreationModal from "./CategoryCreationModal";


const CategoryItemModal = () => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [chosenCategory, setCategory] = useState(null);
    const [show, setShow] = useState(false);

    useEffect(() => {
        if (!show) {
            return;
        }

        const token = localStorage.getItem('token');
        if (!token) {
            setError("No token found");
            setLoading(false);
            return;
        }

        const fetchItems = async () => {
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

        fetchItems();

        return () => {
            setItems([]);
            setError(null);
        };
    }, [show]);

    const convertToEmoji = (unicodeString) => {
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
    useEffect(() => {
        if (chosenCategory) {
            console.log(chosenCategory);
        }
    }, [chosenCategory]);

    const handleCategoryClick = (category) => {
        setCategory(category);
    };
    const handleShow = () => setShow(true);
    const handleClose = () => setShow(false);

    return (
        <>
            <Button variant="primary" onClick={handleShow}>Chose Category</Button>
            <Modal
                show={show}
                onHide={handleClose}
                centered
                style={
                    {
                        display: 'flex',
                        justifyContent: 'center',
                        alignItems: 'center',
                        height: '100%'
                    }
                }
            >
                <Modal.Header closeButton>
                    <Modal.Title>Choose a Category</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <div style={{marginBottom: 25}}>
                        <CategoryCreationModal closeModal={handleClose}/>
                    </div>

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

        </>
    );
}

export default CategoryItemModal;
