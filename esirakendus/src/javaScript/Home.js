import {useEffect, useState} from "react";
import axios from "axios"; // Assuming you are using axios for HTTP requests

export const Home = () => {
    const [data, setData] =useState({})
    useEffect(() => {
        axios
            .get("/") // Replace with the actual URL if necessary
            .then((result) => {
                setData(result); // Make sure `setData` is defined or passed as a prop
                console.log(result);
            })
            .catch((error) => {
                console.log(error);
            });
    }, []); // Empty dependency array to run only once on mount

    return (
        <div>
           fuck yeah
        </div>
    );
};
