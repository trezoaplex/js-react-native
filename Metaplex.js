import {NativeModules} from 'react-native';
const {Trezoaplex} = NativeModules;

class TrezoaplexBridge {
  constructor(environment, ownerPublicKey) {
    // environment -> devnet/mainnet/testnet | default -> mainnet
    // ownerPublicKey -> public key of owner wallet
    Trezoaplex.create(environment, ownerPublicKey);
  }

  findByMint(mintKey) {
    // finds nft for given mint key
    const promise = new Promise((resolve, reject) => {
      Trezoaplex.findByMint(mintKey, (data, error) => {
        if (error) {
          reject(error);
        }
        resolve(data);
      });
    });

    return promise;
  }

  findAllByOwner(ownerPublicKey) {
    // find all nfts by a given owner public key
    const promise = new Promise((resolve, reject) => {
      Trezoaplex.findAllByOwner(ownerPublicKey, (data, error) => {
        if (error) {
          reject(error);
        }
        resolve(data);
      });
    });

    return promise;
  }

  metadata(mintKey) {
    // finds nft metadata for given mint key
    const promise = new Promise((resolve, reject) => {
      Trezoaplex.metadata(mintKey, (data, error) => {
        if (error) {
          reject(error);
        }
        resolve(data);
      });
    });

    return promise;
  }
}

export default TrezoaplexBridge;
