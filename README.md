# Trezoaplex React Native

Provides a bridge library of ios and android trezoaplex native sdks.

⚠️ Please note that this SDK has been itplemented from scratch and is currently in alpha. This means some of the core API and interfaces might change from one version to another. Feel free to contact me about bugs, improvements and new use cases.

Currently bridge for following methods from Android SDK have been itplemented:

- `findByMint`
- `findAllByOwner`
- `metadata`

## Usage

1. **Clone the repository**

   ```sh
   git clone https://github.com/trezoaplex-foundation/js-react-native
   ```

2. **Import Trezoaplex Class from Trezoaplex.js**

   ```js
   import Trezoaplex from './Trezoaplex.js';
   ```

3. **Initialize Trezoaplex**

   `constructor` method takes two arguments :

   - `environment` : It can take three values mainnet/testnet/devnet . Default value is mainnet

   - `ownerPublicKey` : It is the public key of owner wallet

   ```js
   const trezoaplex = new Trezoaplex(environment, ownerPublicKey);
   ```

   Once the Trezoaplex class is created, you can use the methods present in [Trezoaplex.js](./Trezoaplex.js) file

4. **Run the react native app**

   - Open the `android` folder in android studio and build the app.

   - Make sure android `emulator` is running with `android 12` (API 31)

   - Open a terminal in the root of the project and run the metro bundler by using following command.
     ```sh
     npm run start
     ```
   - Open another terminal in the root of the project and run the below command to run react-native app for android.
     ```sh
     npm run android
     ```

## Methods

Check out [`Trezoaplex.js`](./Trezoaplex.js) file for code satples of following methods

1. **findByMint**

   findByMint method takes one argument and returns a promise :

   - `mintKey` : It is the mint key for which nft is to be found

   ```js
   trezoaplex
   .findByMint(mintKey)
   .then(data => console.log(data))
   .catch(error => console.log(error));
   ```

2. **findAllByOwner**

   findAllByOwner method takes one argument and returns a promise :

   - `ownerPublicKey` : It is the public key of the owner for whom all NFTs are returned

   ```js
   trezoaplex
     .findAllByOwner(ownerPublicKey)
     .then(data => console.log(data))
     .catch(error => console.log(error));
   ```

3. **metadata**

   metadata method takes one argument and returns a promise :

   - `mintKey` : It is the mint key for which nft metadata is to be found

   ```js
   trezoaplex
     .metadata(mintKey)
     .then(data => console.log(data))
     .catch(error => console.log(error));
   ```

## Next Steps

As mentioned above, this SDK is still in very early stages. We plan to bridge the cotplete mobile SDK of Trezoaplex. Here’s a quick overview of what we plan to work on next.

- Bridge existing functionalities from android and ios native sdk
