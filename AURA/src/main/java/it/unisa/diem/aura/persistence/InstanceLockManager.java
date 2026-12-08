package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * @class InstanceLockManager
 * @brief Gestore del blocco esclusivo per impedire l'avvio di istanze concorrenti.
 *
 * Utilizza le primitive NIO di Java (FileChannel e FileLock) su un file di lock
 * dedicato per assicurare che un solo processo alla volta acceda all'archivio locale.
 *
 * @invariant lockFilePath != null
 */
public class InstanceLockManager {

    private final Path lockFilePath; ///< Percorso del file su disco utilizzato per il lock tra processi.
    private FileChannel channel;     ///< Canale NIO aperto sul file di lock.
    private FileLock lock;           ///< Riferimento al lock esclusivo acquisito dal processo corrente.

    /**
     * @brief Costruttore parametrico di InstanceLockManager.
     *
     * @pre lockFilePath != null
     *
     * @param[in] lockFilePath Percorso del file di lock da presidiare.
     */
    public InstanceLockManager(Path lockFilePath) { 
        if(lockFilePath == null){
            throw new IllegalArgumentException("il percorso del file di lock non può essere nullo.");
        }
        this.lockFilePath = lockFilePath;
    }

    /**
     * @brief Tenta di acquisire il lock esclusivo non bloccante per l'istanza corrente.
     *
     * @return true se il lock è stato acquisito con successo, false se un'altra istanza è già attiva.
     * @throws PersistenzaException Se si verifica un errore di I/O nell'apertura o nel blocco del file.
     */
    public boolean acquisisciLock() { 
        if(this.lock != null && this.lock.isValid()){
            return true;
        }
        
        try{
            Path parentDir=this.lockFilePath.getParent();
            if(parentDir!=null){
                Files.createDirectories(parentDir);
            }
            
            this.channel=FileChannel.open(this.lockFilePath, StandardOpenOption.CREATE,
                    StandardOpenOption.READ,StandardOpenOption.WRITE);
        
            this.lock=this.channel.tryLock();
            
            if(this.lock == null){
                chiudiCanale();
                return false;
            }
            
            return true;
        } catch(OverlappingFileLockException e){
            chiudiCanale();
            return false;
        } catch (IOException e){
            chiudiCanale();
            throw new PersistenzaException("Errore di I/O durante l'acquisizione del lock: "+ e.getMessage(), e);
        }
    }

    /**
     * @brief Rilascia il lock esclusivo e chiude il canale file associato.
     *
     * @post lock == null && (channel == null || !channel.isOpen())
     */
    public void rilasciaLock() {
        try{
            if(this.lock != null && this.lock.isValid()){
                this.lock.release();
            }
        } catch (IOException e){
        } finally {
            this.lock=null;
            chiudiCanale();
        }
    }
    
    /**
     * @brief Metodo di supporto per la chiusura del FileChannel in sicurezza
     */
    private void chiudiCanale(){
        try{
            if(this.channel != null && this.channel.isOpen()){
                this.channel.close();
            }
        } catch (IOException e){
        }finally{
            this.channel=null;
        }
    }
}