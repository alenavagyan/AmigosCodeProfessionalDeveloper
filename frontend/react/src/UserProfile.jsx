const UserProfile = (props) => {

    let gender = props.gender === 'MALE' ? 'men' : 'women';

    return (
        <div>
            <p>{props.name}</p>
            <p>{props.age}</p>
            <img src ={`https://randomuser.me/api/portraits/${gender}/${props.imageNumber}.jpg`} alt={"Photo"}/>
        </div>
    );
}

export default UserProfile;