import React, {useEffect, useState} from 'react';
import axios from 'axios';
import {Button, Modal, Spinner} from 'react-bootstrap';
import CategoryCreationModal from "./CategoryCreationModal";
import PropTypes from "prop-types";

const CategoryItemModal = ({onCategorySelect}) => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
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
                console.log(error);
            }
        };

        fetchItems().then(() => {
            console.log('Items fetched successfully');
        }).catch((error) => {
            console.log('Fetch error:', error);
        });

        return () => {
            setItems([]);
            setError(null);
        };
    }, [show]);

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    const handleCategoryClick = (category) => {
        onCategorySelect(category);
        console.log(category);
        handleClose();
    };

    const handleShow = () => setShow(true);
    const handleClose = () => setShow(false);

    return (
        <>
            <Button variant="primary" onClick={handleShow}>Choose Category</Button>
            <Modal
                show={show}
                onHide={handleClose}
                centered
                style={{
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                    height: '100%',
                }}
            >
                <Modal.Header closeButton>
                    <Modal.Title>Choose a Category</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <div style={{marginBottom: 25}}>
                        <div>
                            <CategoryCreationModal onCategoryCreate={handleCategoryClick}/>
                        </div>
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
                                onClickCapture={() => handleCategoryClick(item)}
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
};

CategoryItemModal.propTypes = {
    onCategorySelect: PropTypes.func.isRequired,
};

export default CategoryItemModal;
